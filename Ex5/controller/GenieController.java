package com.example.b1_ss02_it211.controller;

import com.example.b1_ss02_it211.entity.MagicFutureEvent;
import com.example.b1_ss02_it211.entity.WishRecord;
import com.example.b1_ss02_it211.service.GenieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/genie")
public class GenieController {

    private final GenieService genieService;

    public GenieController(GenieService genieService) {
        this.genieService = genieService;
    }

    @PostMapping("/wishes/future-event")
    public ResponseEntity<MagicFutureEvent> summonFutureEvent(@RequestBody Map<String, String> body) {
        String title      = body.get("title");
        String category   = body.get("category");
        String targetYear = body.get("targetYear");

        MagicFutureEvent event = genieService.summonFutureEvent(title, category, targetYear);
        return new ResponseEntity<>(event, HttpStatus.CREATED);
    }

    @PatchMapping("/wishes/future-event/{id}/activate")
    public ResponseEntity<MagicFutureEvent> activateFutureEvent(@PathVariable Long id) {
        MagicFutureEvent event = genieService.activateFutureEvent(id);
        return new ResponseEntity<>(event, HttpStatus.OK);
    }

    @GetMapping("/wishes/oracle")
    public ResponseEntity<Map<String, Object>> askOracle() {
        String prophecy = genieService.askOracle();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Thần đèn đã nhìn thấy tương lai của bạn!");
        response.put("prophecy", prophecy);
        response.put("timestamp", LocalDateTime.now().toString());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/wishes/history")
    public ResponseEntity<Map<String, Object>> getWishHistory() {
        List<WishRecord> history = genieService.getWishHistory();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalRecords", history.size());
        response.put("usedWishes", genieService.getUsedWishes());
        response.put("remainingWishes", genieService.getRemainingWishes());
        response.put("history", history);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getGenieStatus() {
        int remaining = genieService.getRemainingWishes();
        int used      = genieService.getUsedWishes();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("genieStatus", remaining > 0 ? "ACTIVE" : "EXHAUSTED");
        response.put("usedWishes", used);
        response.put("remainingWishes", remaining);
        response.put("maxWishes", 3);
        response.put("message", remaining > 0
                ? "Thần đèn vẫn còn " + remaining + " điều ước cho bạn!"
                : "Thần đèn đã ngủ say. Bạn đã dùng hết 3 điều ước!");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/reset")
    public ResponseEntity<Map<String, String>> resetGenie() {
        genieService.reset();

        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Thần đèn đã được hồi phục! 3 điều ước đã sẵn sàng trở lại.");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
