# DreamLake Deye Invertor Bot
## Description
Java-based bot for tracking electricity status.
Bot uses the following services:
1. Deye cloud API for inverter status
2. [KolyBude](https://kolybude.com/)
3. Firebase RT for state storing
4. Telegram Bot API for messaging/reporting

Usage ``java -jar <file.jar> -c config.toml``

## Config file

Update config file according to your needs.

```toml
#telegram bot secret (from botfather)
[reporting]
enable=true
telegram_secret = "<telegram bot secret>"
telegram_chat="@channel_id"
telegram_admin_chat="@channel_admin_id"
types=["charge_status", "update_schedule", "logging"]
logging=false
battery_low = [70, 60, 50, 40, 30, 25, 20]
generator_reporting = 94

[invertor]
enable=true
email = "<email>"
password_sha256 = "<Hashed password>"
app_secret = "<Application secret>"
app_id = "<Application ID>"
device = "<device ID>"

#https://kolybude.com/
[disconnection]
enable=true
region="vinnytsia"
queue="2.1"
client_id="<client id>"
client_secret="<client secret>"

[firebase]
enable=false
auth="<auth info>"
db="<rtdb-name>"

```

