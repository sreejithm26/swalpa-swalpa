import os
from pathlib import Path
from sarvamai import SarvamAI

# Load .env into os.environ without extra dependencies
env_path = Path(__file__).parent / ".env"
if env_path.exists():
    for line in env_path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            key, value = line.split("=", 1)
            os.environ.setdefault(key.strip(), value.strip())

client = SarvamAI(api_subscription_key=os.environ["SARVAM_API_KEY"])

response = client.chat.completions(
    model="sarvam-105b",
    messages=[{"role": "user", "content": "Hello! Say hi in one short sentence."}],
)

print(response.choices[0].message.content)
