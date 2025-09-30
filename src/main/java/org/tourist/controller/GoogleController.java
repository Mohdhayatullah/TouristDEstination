package org.tourist.controller;

//import org.tourist.repo.UserRepo;
import org.tourist.service.GeminiService;
        import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/google")
@CrossOrigin(origins = "http://127.0.0.1:5500")
public class GoogleController {

    private final GeminiService geminiService;

    @GetMapping("/gemini")
    public ResponseEntity<String> createDescription(@RequestParam String place){
        try{
            System.out.println("I am run");
            return ResponseEntity.ok().body(geminiService.generateReply(place));
        }
        catch (Exception e){
            System.out.println("I am failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/images")
    public ResponseEntity<List<String>> getImages(@RequestParam String place)
    {
        try {
            System.out.print("i am images");
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(geminiService.fetchImagesFromGoogle(place));
        }catch (Exception e){
         return   ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
