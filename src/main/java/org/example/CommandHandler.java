package org.example;

import java.util.function.Function;

public class CommandHandler {
    private final KVStore store;

    public CommandHandler(KVStore store) {
        this.store = store;
    }

    public byte[] handleCommand(String cmd, SocketReader socketReader) {
        System.out.printf("Command request %s\n", cmd);
        return switch (cmd) {
            case "GET" -> handle(this::handleGet, socketReader);
            case "SET" -> handle(this::handleSet, socketReader);
            default -> {
                System.err.println("Invalid cmd " + cmd);
                yield StringUtil.InvalidRequest();
            }
        };
    }

    private byte[] handleGet(SocketReader socketReader) {
        byte[] bKey = socketReader.getValue();
        if (bKey == null || StringUtil.isRequestEnd(bKey))
            return StringUtil.InvalidRequest();

        byte[] value = store.get(new String(bKey));
        if (StringUtil.isError(value) || StringUtil.isRequestEnd(value))
            return StringUtil.NotFound();

        return value;
    }

    private byte[] handleSet(SocketReader socketReader) {
        byte[] bKey = socketReader.getValue();
        if (bKey == null || StringUtil.isError(bKey) || StringUtil.isRequestEnd(bKey))
            return StringUtil.InvalidRequest();

        byte[] bValue = socketReader.getValue();
        if (bValue == null || StringUtil.isError(bValue) || StringUtil.isRequestEnd(bValue))
            return StringUtil.InvalidRequest();

        store.set(new String(bKey), bValue);

        return StringUtil.Ok();
    }

    private byte[] handle(Function<SocketReader, byte[]> handler, SocketReader reader) {
        byte[] response = handler.apply(reader);
        if (StringUtil.isInvalidRequest(response))
            return response;

        if (!StringUtil.isRequestEnd(reader.getValue()))
            return StringUtil.InvalidRequest();

        return response;
    }
}
