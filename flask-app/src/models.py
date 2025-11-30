from sqlalchemy import Column, Integer, String, ForeignKey, create_engine
from sqlalchemy.orm import relationship, declarative_base, Session

DATABASE_URL = "sqlite:///data/smarthome.db"
Base = declarative_base()
engine = create_engine(DATABASE_URL, echo=False)


class Device(Base):
    __tablename__ = "devices"

    id = Column(Integer, primary_key=True, autoincrement=True)
    name = Column(String, nullable=False)
    room = Column(String, nullable=False)
    type = Column(String, nullable=False)

    states = relationship(
        "DeviceState",
        back_populates="device",
        cascade="all, delete-orphan",
        lazy="joined"
    )

    def to_dict(self):
        return {
            "name": self.name,
            "room": self.room,
            "type": self.type,
            "state": {
                "stateType": self.type,
                **{s.key: self._parse_value(s.value) for s in self.states}
            }
        }

    @staticmethod
    def _parse_value(value):
        if value is None:
            return None
        if isinstance(value, str):
            if value.lower() in ("true", "false"):
                return value.lower() == "true"
            try:
                return int(value)
            except ValueError:
                pass
            try:
                return float(value)
            except ValueError:
                pass
            return value
        return value


class DeviceState(Base):
    __tablename__ = "device_states"

    device_id = Column(Integer, ForeignKey("devices.id"), primary_key=True)
    key = Column(String, primary_key=True)
    value = Column(String, nullable=False)

    device = relationship("Device", back_populates="states")


def init_db():
    Base.metadata.create_all(engine)


def add_device(name, room, type_, state_dict):
    with Session(engine) as session:
        existing = session.query(Device).filter_by(name=name, room=room).first()
        if existing:
            return None

        device = Device(name=name, room=room, type=type_)
        for k, v in state_dict.items():
            if k != "type":
                device.states.append(DeviceState(key=k, value=str(v)))

        session.add(device)
        session.commit()
        return device.to_dict()


def get_all_devices():
    with Session(engine) as session:
        devices = session.query(Device).all()
        return [d.to_dict() for d in devices]


def update_device_state(name, room, new_state):
    with Session(engine) as session:
        device = session.query(Device).filter_by(name=name, room=room).first()
        if not device:
            return None, f"Device '{name}' in '{room}' not found"

        if "stateType" in new_state:
            return None, "Modification of device type is not allowed"

        existing_keys = {s.key for s in device.states}
        invalid_keys = [k for k in new_state.keys() if k not in existing_keys]
        if invalid_keys:
            return None, f"Invalid state keys: {invalid_keys}"

        for state in device.states:
            if state.key in new_state:
                state.value = str(new_state[state.key])

        session.commit()
        return device.to_dict(), None
