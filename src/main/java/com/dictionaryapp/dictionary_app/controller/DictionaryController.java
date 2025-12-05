package com.dictionaryapp.dictionary_app.controller;

import com.dictionaryapp.dictionary_app.service.DictionaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/dictionary")
@CrossOrigin(origins = "*")
public class DictionaryController {

    @Autowired
    private DictionaryService dictionaryService;

    @GetMapping("/{word}")
    public ResponseEntity<Map<String, Object>> getWord(@PathVariable String word) {
        Map<String, Object> resp = dictionaryService.getWordData(word);
        return ResponseEntity.ok(resp);
    }

    // quick test endpoint to check connectivity
    @GetMapping("/test-remote")
    public ResponseEntity<String> testRemote() {
        try {
            // simple ping to dictionary API
            var s = new RestTemplate().getForObject("https://api.dictionaryapi.dev/api/v2/entries/en/hello", String.class);
            return ResponseEntity.ok("REMOTE_OK");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("REMOTE_ERR: " + e.getMessage());
        }
    }
}

