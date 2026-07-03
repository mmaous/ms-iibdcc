from langchain_core.messages import HumanMessage

from agents.graph import build_graph


def main():
    print("Compiling Agentic RAG System...")
    app = build_graph()

    print("\n⚖️  -  Welcome to the Moroccan Labor Law AI  -  ⚖️")
    print("Type 'exit' or 'quit' to stop.\n")

    while True:
        user_input = input("You: ")
        if user_input.lower() in ["exit", "quit"]:
            break

        initial_state = {"messages": [HumanMessage(content=user_input)]}

        # Stream the agent's process steps
        for event in app.stream(initial_state):
            # event is a dictionary where the key is the node name (e.g., 'agent' or 'tools')
            for node_name, node_state in event.items():
                # ONLY print outputs that come directly from the AI agent node
                if node_name == "agent":
                    last_message = node_state["messages"][-1]

                    # Ensure it has text content (and isn't just a silent tool-call command)
                    if last_message.content:
                        print(f"\nAI: {last_message.content}\n")


if __name__ == "__main__":
    main()
