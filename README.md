# Ollama Companion — Minecraft 1.21.1 / NeoForge

This repository contains the NeoForge mod source and GitHub Actions build workflow.

## Automatic build
Open **Actions** → **Build mod JAR** → latest successful run → **Artifacts** and download `ollama-companion-neoforge-1.21.1`. The ZIP contains the compiled mod JAR.

## Setup
- Minecraft 1.21.1 with NeoForge 21.1.x and Java 21.
- Ollama running at `http://localhost:11434`.
- Install a model, for example `ollama pull qwen2.5:7b`.
- Configure `config/ollama_companion-common.toml` after first launch.
- Chat with `@ai hello` or `/ai hello`.
- Commands: `/ollama test`, `/ollama status`, `/ollama summon`, `/ollama dismiss`, `/ollama forget`.

Note: current build provides Ollama chat and a summonable wolf companion. Autonomous mining/building tasks are not yet implemented in this initial GitHub build.
