import json

from langchain_community.retrievers import BM25Retriever
from langchain_core.documents import Document
from langchain_core.tools import create_retriever_tool


def get_retriever_tool():
    # 1. Load your perfect JSON data directly
    with open("data/raw/cleaned_articles.json", "r", encoding="utf-8") as f:
        articles = json.load(f)

    # 2. Convert to LangChain Documents
    documents = []
    for art in articles:
        documents.append(
            Document(
                page_content=art["content"],
                metadata={"article_number": art["article_number"]},
            )
        )

    # 3. Use BM25 Keyword Search instead of Vector Embeddings
    retriever = BM25Retriever.from_documents(documents)
    retriever.k = 5  # Return top 5 exact keyword matches

    # 4. Create the tool
    retriever_tool = create_retriever_tool(
        retriever,
        name="moroccan_labor_law_retriever",
        description="Recherche par mots-clés dans le Code du Travail. Utilise 2 ou 3 mots-clés stricts (ex: 'congé maternité').",
    )

    return retriever_tool


if __name__ == "__main__":
    # Test it right now!
    tool = get_retriever_tool()
