\# Learning Spring AI 🤖



My notes on the core AI concepts I learned while starting with Spring AI.



\## What I Learned



| # | Topic | In one line |

|---|-------|-------------|

| 1 | \[AI](#1-artificial-intelligence-ai) | Machines doing tasks that need human intelligence |

| 2 | \[ML](#2-machine-learning-ml) | Machines learning patterns from data |

| 3 | \[DL](#3-deep-learning-dl) | ML with multi-layered neural networks |

| 4 | \[LLM](#4-large-language-model-llm) | Large models that generate human-like text |

| 5 | \[Tokens](#5-tokens-and-tokenization) | Small pieces of text a model processes |

| 6 | \[Context Window](#6-context-window) | How much a model can handle at once |

| 7 | \[Prompt](#7-prompt) | The input you give to an LLM |

| 8 | \[Embedding](#8-embedding) | Meaning represented as numbers |

| 9 | \[Vector Database](#9-vector-database--vector-store) | Storage for finding similar embeddings |

| 10 | \[RAG](#10-retrieval-augmented-generation-rag) | Connecting an LLM to your own data |

| 11 | \[Hallucination](#11-hallucination) | Confident but wrong answers |

| 12 | \[Agent](#12-agent) | AI that plans and uses tools |

| 13 | \[MCP](#13-model-context-protocol-mcp) | A standard for connecting AI to tools and data |

| 14 | \[Spring AI / LangChain4j](#14-spring-ai-and-langchain4j) | Java frameworks for building AI apps |



\---



\## 1. Artificial Intelligence (AI)



The broad science of making machines perform tasks that normally require human intelligence, such as learning, reasoning, problem-solving and decision-making.



\## 2. Machine Learning (ML)



A subset of AI where machines learn patterns from data and improve without being explicitly programmed.



\## 3. Deep Learning (DL)



A type of ML that uses multi-layered neural networks (inspired by the human brain) to learn complex patterns.



```text

AI  ⊃  ML  ⊃  DL

```



\## 4. Large Language Model (LLM)



A very large neural network trained on massive amounts of text data. It predicts the next token and can generate human-like text.



\## 5. Tokens and Tokenization



A \*\*token\*\* is a small piece of text that the model processes. \*\*Tokenization\*\* is splitting text into tokens. A word is often 1–3 tokens.



\## 6. Context Window



The maximum number of tokens an LLM can handle in one conversation (input + output).



\## 7. Prompt



The text or input you give to the LLM. Good prompting gives better results.



\*\*Formula:\*\* `Role + Task + Context + Format = Powerful Prompt`



\*\*Example:\*\*



> Act as a senior DevOps engineer and explain Docker to a beginner developer using simple examples and bullet points.



\## 8. Embedding



Converting text into a list of numbers (a vector) that represents its meaning.



```text

"Spring Boot tutorial"  →  \[0.15, -0.42, 0.69, ...]

```



Words with similar meanings, like "cat" and "kitten", get nearby numbers.



\## 9. Vector Database / Vector Store



A database designed to store embeddings and find similar vectors quickly.



```text

Documents  →  Embeddings  →  Vector Database

```



\## 10. Retrieval Augmented Generation (RAG)



A technique to connect an LLM with your private data:



1\. Retrieve relevant information

2\. Add it to the prompt

3\. Generate a grounded answer



```text

Without RAG:  LLM              →  Made-up answer   ❌

With RAG:     Your data + LLM  →  Grounded answer  ✅

```



RAG reduces hallucinations, but does not remove them completely.



\## 11. Hallucination



When an LLM generates information that sounds confident but is factually incorrect.



\## 12. Agent



An AI system that can reason, use tools, plan steps and work towards complex goals with some autonomy.



\## 13. Model Context Protocol (MCP)



A standard way for AI applications and agents to connect to external tools and data.



\## 14. Spring AI and LangChain4j



Java frameworks that make it easy to connect LLMs, tools and memory. They work like Spring Boot for AI: they handle the boilerplate so you can focus on your logic.

