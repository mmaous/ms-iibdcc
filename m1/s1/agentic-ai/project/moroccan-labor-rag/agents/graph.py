from typing import Annotated, Sequence, TypedDict

from langchain_core.messages import BaseMessage, SystemMessage
from langchain_ollama import ChatOllama
from langgraph.graph import END, StateGraph
from langgraph.graph.message import add_messages
from langgraph.prebuilt import ToolNode

from tools.retriever import get_retriever_tool


# 1. Define the State (The agent's memory)
class AgentState(TypedDict):
    # add_messages ensures new turns append to the conversation history
    messages: Annotated[Sequence[BaseMessage], add_messages]


def call_model(state: AgentState):
    print("🧠 [Agent] Thinking...")

    # 1. The System Prompt
    system_prompt = SystemMessage(
        content="""Tu es un robot d'extraction strict. Tu n'as AUCUNE connaissance générale.
        RÈGLES ABSOLUES :
        1. RECHERCHE : Utilise 2 ou 3 mots-clés maximum (ex: "rupture CDD dommages").
        2. INTERDICTION D'INVENTER : Si l'outil ne te donne pas la réponse exacte, tu DOIS dire EXACTEMENT ET UNIQUEMENT : "Je ne trouve pas cette information dans le texte."
        3. INTERDICTION DE CONTINUER : Il est strictement interdit d'ajouter des mots comme "Cependant", "Toutefois", ou de donner des conseils généraux.
        4. Si tu trouves la réponse dans le texte, résume-la simplement.
        """
    )
    # 2. Combine the system prompt with the user's conversation history
    messages_to_pass = [system_prompt] + list(state["messages"])

    # Initialize Llama 3.1
    llm = ChatOllama(model="llama3.1", temperature=0)

    # Give the LLM access to the tool
    tools = [get_retriever_tool()]
    llm_with_tools = llm.bind_tools(tools)

    # Generate response
    response = llm_with_tools.invoke(messages_to_pass)

    return {"messages": [response]}


# 3. Define the Routing Logic
def should_continue(state: AgentState):
    last_message = state["messages"][-1]

    # If the LLM decides it needs to search the database, route to the tool node
    if last_message.tool_calls:
        print("🔍 [Agent] I need more information. Searching the database...")
        return "tools"

    # If it has its answer (or didn't need the tool), finish the graph
    print("✅ [Agent] I have my final answer.")
    return END


def build_graph():
    workflow = StateGraph(AgentState)
    workflow.add_node("agent", call_model)

    tool_node = ToolNode(tools=[get_retriever_tool()])
    workflow.add_node("tools", tool_node)

    workflow.set_entry_point("agent")

    workflow.add_conditional_edges(
        "agent", should_continue, {"tools": "tools", END: END}
    )

    workflow.add_edge("tools", "agent")
    return workflow.compile()
