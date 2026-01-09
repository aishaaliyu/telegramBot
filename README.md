# Telegram Bot (Scala + Play + Apache Pekko)

A minimal Telegram bot built with **Scala**, **Play Framework**, and **Apache Pekko**.

---

## Prerequisites
- Java (JDK 17+ recommended)
- sbt
- A Telegram bot token from **@BotFather**

---

## Setup

### 1) Create a bot token
1. Open Telegram and start a chat with **@BotFather**
2. Create a bot using `/newbot`
3. Copy the token you receive (looks like `123456:ABCDEF...`)

### 2) Export environment variables
```bash
export TELEGRAM_BOT_TOKEN="YOUR_TOKEN_HERE"
# optional (only if using webhooks with secret verification):
export TELEGRAM_WEBHOOK_SECRET="YOUR_SECRET_HERE"
```

### 3) Run the app
```bash
sbt run
```

App will start at:
- http://localhost:9000

Health check:
```bash
curl -i http://localhost:9000/health
```

---

## How it works (high level)
- Telegram delivers an **update** (JSON payload)
- call the `/telegram/webhook` endpoint and pass message in request body
- `BotActor` processes the update
- `TelegramClient` calls Telegram’s API (`sendMessage`) to send message

---

### 1) Start the app
```bash
sbt run
```

### 1) Get Chat Id
- Start chat with new bot created
- Using your telegram token
bash
```
 curl -sS "https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/getUpdates" | cat echo
```
- copy chat id from response to be used in sending message back to bot

### 3) Send a message to your bot
- Call the `/telegram/webhook` endpoint and pass message in request body
- The bot should recieve a message with with: `Echo: hi`

Note: to send message you need to update chat id with id copied from previous step
---

## Example of the webhook endpoint
This uses your Play endpoint to send message to telegram.

```bash
curl -i -X POST "http://localhost:9000/telegram/webhook"   -H "Content-Type: application/json"   -H "X-Telegram-Bot-Api-Secret-Token: ${TELEGRAM_WEBHOOK_SECRET:-}"   -d '{"update_id":1,"message":{"message_id":1,"date":0,"chat":{"id":123,"type":"private"},"text":"hi"}}'
```

---

## Unit tests
```bash
sbt test
```

---

## Common issues

### `401 Unauthorized` from Telegram API (`getMe`)
Your token is missing or invalid.

```bash
export TELEGRAM_BOT_TOKEN="123456:ABCDEF..."
curl -i "https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/getMe"
```

