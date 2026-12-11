FROM python:3.12-slim
WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY main.py .
COPY aggregate.py .
COPY geo.py .
CMD ["python", "main.py"]
