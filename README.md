# LongVideoAI — Easy Setup

This version adds an Android **⚙ Setup** screen. The app stores only the backend URL on the phone. **Do not put Kling/OpenAI API keys in the Android app.** Keep provider keys on the backend.

## Phone user
1. Install the Android app.
2. Tap **⚙ Setup**.
3. Enter your HTTPS backend URL.
4. Save.
5. Write a story and tap **Generate Long Video**.

## Backend owner
Inside `backend`, create `.env` from `.env.example` and set the provider keys. Then run the Node server with FFmpeg available.

Required: `KLING_API_KEY`
Optional voice: `OPENAI_API_KEY`

The backend serves generated MP4 files from `/media`.
