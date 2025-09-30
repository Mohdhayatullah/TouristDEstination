package org.tourist.service;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.tourist.dto.DestinationDto;
import org.tourist.dto.Item;
import org.tourist.dto.ReviewDto;
import org.tourist.entity.Destination;
import org.tourist.repository.DestinationRepository;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationRepository repository;
    private final ModelMapper modelMapper;
    private final GeminiService geminiService;




    // --- CRUD (unchanged) ---
    public List<DestinationDto> getAll()
    {
       List<Destination> destinations = repository.findAll();
       return destinations.stream()
               .map(tourist -> modelMapper.map(tourist,DestinationDto.class))
               .toList();
    }


    public DestinationDto getById(Long id)
    { Destination destination = repository.findById(id).orElseThrow(()-> new IllegalArgumentException("No found "));
        return modelMapper.map(destination,DestinationDto.class);
    }

    public DestinationDto save(DestinationDto d)
    {
//        d.setId(null); // force Hibernate to INSERT instead of MERGE
//
//        if (d.getDescription()==null || d.getDescription().isBlank()) {
//            d.setDescription(geminiService.generateReply(d.getName()));
//        }
//        if (d.getHeroImageURL()==null || d.getHeroImageURL().isEmpty()) {
//            List<String> imgs = geminiService.fetchImagesFromGoogle(d.getName());
//            if (!imgs.isEmpty()) d.setHeroImageURL(imgs);
//        }
//
//        Destination destination = modelMapper.map(d,Destination.class);
//        repository.save(destination);
//        return d;
        DestinationDto destinationDto = new DestinationDto();
        try{
           if(d != null){
               destinationDto.setName(d.getName());
               destinationDto.setCountry(d.getCountry());
               destinationDto.setHeroImageURL(d.getHeroImageURL());
               destinationDto.setRegion(d.getRegion());
               destinationDto.setDescription(d.getDescription());
               destinationDto.setAverageRating(d.getAverageRating());
               destinationDto.setReviewCount(d.getReviewCount());
               destinationDto.setReviews(d.getReviews());
               destinationDto.setFavorites(d.getFavorites());
               destinationDto.setBestSeason(d.getBestSeason());
//               System.out.println("destination here dto "+destinationDto.getName()+" ------"+destinationDto.getHeroImageURL());
           }
           Destination saved = modelMapper.map(destinationDto,Destination.class);
//            System.out.println("create dto"+saved.getName()+"\n----"+saved.getId()+"\n------"+saved.getHeroImageURL()+"\n"+saved.getCountry()+"\n"+saved.getDescription());
           repository.save(saved);
           return destinationDto;
        }catch (Exception e){
           return destinationDto;
        }

    }

    // -----------------------------------------------------------------
    // 4️⃣  SEARCH – **NEW** logic that fills country/region/bestSeason
    // -----------------------------------------------------------------
    public List<DestinationDto> search(String query) {
        // ---- 1️⃣ Try the database first ----
        List<Destination> dbMatches = repository.findByNameContainingIgnoreCase(query);
        if (dbMatches != null && !dbMatches.isEmpty()) {
            return dbMatches.stream()
                    .map(dest -> modelMapper.map(dest, DestinationDto.class))
                    .toList();
        }

        // ---- 2️⃣ No DB rows → build a dynamic DTO ----
        DestinationDto dto = new DestinationDto();
        dto.setName(formatTitle(query));

        // 2‑a️⃣ Description
        String description = geminiService.generateReply("Write a travel description for " + query);
        dto.setDescription(description);

        // 2‑b️⃣ Images
        List<String> images = geminiService.fetchImagesFromGoogle(query);
        dto.setHeroImageURL(images != null ? images : new ArrayList<>());
//        dto.setHeroImageURL(images!= null ? images);
        // 2‑c️⃣ **NEW** – country, region, bestSeason from Gemini
        Map<String, String> locationInfo = geminiService.generateLocationDetails(query);
        dto.setCountry(locationInfo.get("country"));
        dto.setRegion(locationInfo.get("region"));
        dto.setBestSeason(locationInfo.get("bestSeason"));

        // 2‑d️⃣ Rating placeholders (you can replace with real logic later)
        DestinationDto dto1 = new DestinationDto();
        dto.setAverageRating(dto1.getAverageRating());
        dto.setReviewCount(1000);
        dto.setFavorites(new ArrayList<>());
        dto.setReviews(new ArrayList<>());

        // ---- 3️⃣ OPTIONAL: persist the generated record ----
        try {
            System.out.println("create dto "+dto.getName()+"\n------"+dto.getHeroImageURL()+"\n"+dto.getCountry());
            Destination entity = modelMapper.map(dto, Destination.class);
            System.out.println("create dto"+entity.getName()+"\n----"+entity.getId()+"\n------"+entity.getHeroImageURL()+"\n"+entity.getCountry()+"\n"+entity.getDescription());
            repository.save(entity);
        } catch (Exception e) {
            // If something still violates constraints we just log – the DTO is still returned
            System.err.println("Persist error (non‑fatal): " + e.getMessage());
        }

        return List.of(dto);
    }

    // -----------------------------------------------------------------
    // Helper: make first letter uppercase (nice UI title)
    // -----------------------------------------------------------------
    private String formatTitle(String raw) {
        if (raw == null || raw.isBlank()) return raw;
        return raw.substring(0, 1).toUpperCase() + raw.substring(1).toLowerCase();
    }

    // -----------------------------------------------------------------
    // 5️⃣  GET‑TRENDING (unchanged – just fixed the stream mapping)
    // -----------------------------------------------------------------
    public List<DestinationDto> getTrending() {
        List<Destination> list = repository.findTopAllByOrderByReviewCountDesc();
        return list.stream()
                .map(test -> modelMapper.map(test, DestinationDto.class))
                .limit(6)
                .toList();
    }

    public Destination updateDestination(Long id, Destination destination) {
        return null;
    }

    public void deleteAllDestination() {
        repository.deleteAll();
    }
}