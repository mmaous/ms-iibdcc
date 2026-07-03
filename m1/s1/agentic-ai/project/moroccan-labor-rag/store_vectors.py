import json

from langchain_chroma import Chroma
from langchain_core.documents import Document
from langchain_ollama import OllamaEmbeddings
from langchain_text_splitters import RecursiveCharacterTextSplitter


def create_vector_store():
    print("Loading cleaned articles...")
    with open("data/raw/cleaned_articles.json", "r", encoding="utf-8") as f:
        articles = json.load(f)

    # Transform JSON objects into LangChain Document objects
    documents = []
    for art in articles:
        doc = Document(
            page_content=art["content"],
            metadata={"article_number": art["article_number"], "source": art["source"]},
        )
        documents.append(doc)

    print("Splitting documents into smaller chunks to fit the embedding window...")
    # This ensures no chunk is larger than 1000 characters, with a 200 character overlap
    # to maintain context between split chunks.
    text_splitter = RecursiveCharacterTextSplitter(
        chunk_size=1000, chunk_overlap=200, separators=["\n\n", "\n", ".", " ", ""]
    )
    split_chunks = text_splitter.split_documents(documents)

    print(f"Split {len(documents)} articles into {len(split_chunks)} safe chunks.")

    print("Initializing Ollama Embeddings (nomic-embed-text)...")
    embeddings = OllamaEmbeddings(model="nomic-embed-text")

    print("Creating local Chroma vector store inside data/vectorstore...")
    vector_store = Chroma.from_documents(
        documents=split_chunks,
        embedding=embeddings,
        persist_directory="data/vectorstore",
    )

    print("Vector store successfully created and persisted!")


if __name__ == "__main__":
    create_vector_store()
