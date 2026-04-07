from fastapi import FastAPI
from pydantic import BaseModel
from transformers import pipeline

app = FastAPI()

# Load model once
summarizer = pipeline("summarization", model="facebook/bart-large-cnn")

class TextData(BaseModel):
    text: str

@app.post("/summarize")
def summarize(data: TextData):
    text = data.text

    # Limit size for performance
    text = text[:3000]

    result = summarizer(
        text,
        max_length=500,
        min_length=30,
        do_sample=False
    )[0]

    summary = result["summary_text"]

    return {
        "success": True,
        "summary": summary,
        "original_length": len(text),
        "summary_length": len(summary)
    }
