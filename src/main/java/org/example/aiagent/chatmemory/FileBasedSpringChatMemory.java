package org.example.aiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.util.DefaultInstantiatorStrategy;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.memory.ChatMemory;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileBasedSpringChatMemory implements ChatMemory {

    private final String baseDir;

    private static final Kryo kryo = new Kryo();

    static {
        kryo.setRegistrationRequired(false);
        kryo.setInstantiatorStrategy(
                new DefaultInstantiatorStrategy(new StdInstantiatorStrategy())
        );
    }

    public FileBasedSpringChatMemory(String baseDir) {
        this.baseDir = baseDir;

        File dir = new File(baseDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // ===================== core API =====================

    @Override
    public List<Message> get(String conversationId) {
        File file = getFile(conversationId);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Input input = new Input(new FileInputStream(file))) {
            return kryo.readObject(input, ArrayList.class);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public void add(String conversationId, Message message) {
        List<Message> messages = get(conversationId);
        messages.add(message);
        save(conversationId, messages);
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        List<Message> existing = get(conversationId);
        existing.addAll(messages);
        save(conversationId, existing);
    }
    @Override
    public void clear(String conversationId) {
        File file = getFile(conversationId);
        if (file.exists()) {
            file.delete();
        }
    }

    // ===================== persistence =====================

    private void save(String conversationId, List<Message> messages) {
        File file = getFile(conversationId);

        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeObject(output, messages);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private File getFile(String conversationId) {
        return new File(baseDir, conversationId + ".kryo");
    }
}