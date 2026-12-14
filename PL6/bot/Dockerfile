FROM python:3.12
WORKDIR /app
RUN pip install wheel slixmpp==1.8.6
COPY bot.py .
ENV PYTHONUNBUFFERED=1
CMD ["python3", "bot.py"]
