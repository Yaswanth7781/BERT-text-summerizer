from fastapi import FastAPI
from pydantic import BaseModel
from transformers import pipeline

app = FastAPI()

# Load T5 model
summarizer = pipeline("summarization", model="t5-base", tokenizer="t5-base")

class TextData(BaseModel):
    text: str

@app.post("/summarize")
def summarize(data: TextData):
    text = data.text

    # T5 requires prefix
    text = "summarize: " + text

    # Limit size for performance
    text = text[:3000]

    result = summarizer(
        text,
        max_length=150,   # T5 prefers shorter summaries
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
