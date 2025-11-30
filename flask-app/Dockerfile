FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
COPY src/app.py .
COPY src/models.py .
COPY device_types.json ./

RUN pip install --no-cache-dir -r requirements.txt

EXPOSE 5000

CMD ["python", "app.py"]