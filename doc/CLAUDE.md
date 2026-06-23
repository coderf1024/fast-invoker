# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an IntelliJ Platform plugin called "Fast-invoke" that enables runtime method invocation in Java applications. The plugin attaches to running JVM processes via Java agents and provides a UI for invoking methods with custom parameters.

## Build Commands

This project uses Gradle without a wrapper. Use your system's `gradle` command:

- `gradle build` - compile and package the plugin
- `gradle runIde` - launch a sandbox IntelliJ IDE with the plugin installed for manual testing
- `gradle test` - run tests
- `gradle verifyPlugin` - validate plugin compatibility with target IntelliJ versions

## Architecture

The plugin follows IntelliJ Platform plugin architecture with these key components:

**Agent-based invocation**: The plugin extracts `invoker-agent-1.0.2.jar` from resources to `~/.fast-invoker/` and attaches it to target JVM processes using the Java Attach API (`com.sun.tools.attach.VirtualMachine`). The agent enables runtime method invocation via WebSocket communication.

**Tool window**: `FastInvokerToolWindow` provides the main UI with two tabs - one for method invocation and one for history. The window is anchored to the right side of the IDE.

**Line markers**: `InvokeLineMarker` adds gutter icons next to Java methods, allowing quick invocation from the editor.

**Persistence**: Plugin state is managed through IntelliJ's persistent state components (`InvokeHistoryConfig`, `InvokeScriptConfig`, `AttachStatusManger`).

**Communication flow**: Plugin → WebSocket → Agent (in target JVM) → Method invocation → Response → Plugin UI

## Key Dependencies

- IntelliJ Platform 2025.2 (Community Edition)
- Java 17
- fastjson2 for JSON serialization
- Java-WebSocket for agent communication
- Hutool for utilities
- Groovy for script evaluation

## Development Notes

When modifying the agent jar (`src/main/resources/lib/invoker-agent-1.0.2.jar`), update the version constant in `AgentLoader.java` and ensure the plugin refreshes the extracted agent file.

The plugin requires `com.intellij.java`, `com.intellij.modules.json`, and `org.intellij.groovy` bundled plugins to be available in the target IDE.
