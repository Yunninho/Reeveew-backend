package reeveew.persistence;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

public final class JsonStorage {

    public static final Path DATA_DIR      = Paths.get("data");
    public static final Path USERS_FILE    = DATA_DIR.resolve("usuarios.json");
    public static final Path POKEMONS_FILE = DATA_DIR.resolve("pokemons.json");
    public static final Path REVIEWS_FILE  = DATA_DIR.resolve("reviews.json");
    public static final Path COMENTARIOS_FILE = DATA_DIR.resolve("comentarios.json");

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                    (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>)
                    (json, type, ctx) -> LocalDateTime.parse(json.getAsString()))
            .registerTypeAdapter(Integer.class, (JsonDeserializer<Integer>)
                    (json, type, ctx) -> parseInteger(json))
            .registerTypeAdapter(Integer.TYPE, (JsonDeserializer<Integer>)
                    (json, type, ctx) -> parseInteger(json))
            .create();

    private static int parseInteger(JsonElement json) {
        if (json == null || json.isJsonNull()) {
            return 0;
        }
        try {
            return json.getAsInt();
        } catch (RuntimeException e) {
            String value = json.getAsString().replaceAll("[^0-9.-]", "");
            if (value.isEmpty()) {
                return 0;
            }
            try {
                return (int) Double.parseDouble(value);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
    }

    private JsonStorage() {} 

    public static <T> List<T> loadList(Path path, Type listType) {
        if (!Files.exists(path)) return new ArrayList<>();
        try (Reader r = Files.newBufferedReader(path)) {
            List<T> data = GSON.fromJson(r, listType);
            return data != null ? data : new ArrayList<>();
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar " + path, e);
        }
    }

    public static void save(Path path, Object data) {
        try {
            Files.createDirectories(path.getParent()); 
            try (Writer w = Files.newBufferedWriter(path)) {
                GSON.toJson(data, w);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar " + path, e);
        }
    }

    public static Type listOf(Class<?> clazz) {
        return TypeToken.getParameterized(List.class, clazz).getType();
    }
}