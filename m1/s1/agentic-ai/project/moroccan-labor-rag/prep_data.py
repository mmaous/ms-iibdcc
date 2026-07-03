import json
import re

import fitz  # PyMuPDF


def extract_and_chunk_pdf(pdf_path, output_path):
    print(f"Reading {pdf_path}...")
    doc = fitz.open(pdf_path)
    full_text = ""

    # 1. Extract all text
    for page_num in range(len(doc)):
        page = doc.load_page(page_num)
        full_text += page.get_text("text") + "\n"

    # 2. Basic Cleaning (fix line breaks)
    full_text = full_text.replace("-\n", "")

    # 3. Robust Chunking by Article
    # This new regex matches "Article premier", "Article 1", "Article 2.", "Article 3 -", etc.
    # It accounts for words, digits, and inconsistent punctuation.
    articles = re.split(r"(?i)\bArticle\s+(?:premier|\d+)[^\n]*", full_text)

    chunks = []
    # articles[0] is the preamble/table of contents. We skip it and keep the rest.
    for i, article_text in enumerate(articles[1:], start=1):
        clean_text = article_text.strip()

        # Only save chunks that actually have text in them
        if len(clean_text) > 10:
            chunks.append(
                {
                    "article_number": i,
                    "content": clean_text,
                    "source": "Code du Travail (FR)",
                }
            )

    # 4. Save to JSON
    with open(output_path, "w", encoding="utf-8") as f:
        json.dump(chunks, f, ensure_ascii=False, indent=4)

    print(f"Successfully saved {len(chunks)} articles to {output_path}")


if __name__ == "__main__":
    extract_and_chunk_pdf(
        "data/raw/labor_code_fr.pdf", "data/raw/cleaned_articles.json"
    )
