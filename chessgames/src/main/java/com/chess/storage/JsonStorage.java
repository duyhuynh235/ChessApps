package com.chess.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;


public class JsonStorage {
    // Capture generic List<GameRecord> type at runtime for Gson deserialization
    private static final Type RECORD_LIST_TYPE = new TypeToken<List<GameRecord>>(){}.getType();
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            // Serialize/deserialize LocalDate as ISO-8601 string to avoid Java module reflection errors
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                    src == null ? null : new JsonPrimitive(src.toString()))
            .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                    json == null ? null : LocalDate.parse(json.getAsString()))
            .create();

    public void save(List<GameRecord> records, Path filePath){
        try{
            // Ensure parent directories exist before writing the JSON file
            Path parent = filePath.getParent();
            if(parent!=null){
                Files.createDirectories(parent);
            }
            String json = gson.toJson(records);
            Files.writeString(filePath,json,StandardCharsets.UTF_8);
        } catch(IOException e){
            throw new UncheckedIOException("Failed to save game records to " + filePath, e);
        }
    }

    public List<GameRecord> load(Path filePath){
        // Return empty list if no history file has been created yet
        if(!Files.exists(filePath)){
            return new ArrayList<>();
        }
        try{
            String json = Files.readString(filePath, StandardCharsets.UTF_8);
            if(json.isBlank()){
                return new ArrayList<>();
            }
            List<GameRecord> records = gson.fromJson(json, RECORD_LIST_TYPE);
            return records != null ? records : new ArrayList<>();
        } catch (IOException  e){
            throw new UncheckedIOException("Failed to load game records from "+filePath,e);
        }
    }
}
