"""Chat no terminal com um modelo local através do Ollama."""
import json
import urllib.error
import urllib.request

URL = "http://localhost:11434/api/chat"
MODELO = "llama3"


def perguntar(mensagens):
    dados = json.dumps({"model": MODELO, "messages": mensagens, "stream": False})
    pedido = urllib.request.Request(
        URL, data=dados.encode(), headers={"Content-Type": "application/json"}
    )
    with urllib.request.urlopen(pedido, timeout=300) as resposta:
        return json.load(resposta)["message"]["content"]


def main():
    historico = []
    print("Escreva 'sair' para terminar.")
    while True:
        texto = input("\nVocê: ").strip()
        if texto.lower() == "sair":
            break
        if not texto:
            continue
        historico.append({"role": "user", "content": texto})
        try:
            resposta = perguntar(historico)
        except urllib.error.URLError as erro:
            historico.pop()
            print(f"Erro: {erro}. O Ollama está a correr e o modelo foi instalado?")
            continue
        historico.append({"role": "assistant", "content": resposta})
        print(f"\nIA: {resposta}")


if __name__ == "__main__":
    main()
