//package com.matchfinder.com.matchfinder.controller;
//
//import com.matchfinder.com.matchfinder.entity.*;
//import com.matchfinder.repository.package com.matchfinder.entity;.com.TeamRepository;
//import com.matchfinder.service.package com.matchfinder.entity;.com.TeamService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.com.matchfinder.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.com.matchfinder.security.core.userdetails.UserDetails;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.nio.file.*;
//import java.time.LocalDate;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/teams")
//@RequiredArgsConstructor
//public class TeamController {
//
//    private final TeamService    teamService;
//    private final TeamRepository teamRepository;
//
//    @GetMapping
//    public ResponseEntity<List<Team>> getAll() {
//        return ResponseEntity.ok(teamService.getAllTeams());
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<Team> getById(@PathVariable Long id) {
//        return ResponseEntity.ok(teamService.getTeamById(id));
//    }
//
//    @GetMapping("/district/{district}")
//    public ResponseEntity<List<Team>> byDistrict(@PathVariable String district) {
//        try {
//            District d = District.valueOf(district.toUpperCase());
//            return ResponseEntity.ok(teamService.getTeamsByDistrict(d));
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.badRequest().build();
//        }
//    }
//
//    @GetMapping("/available")
//    public ResponseEntity<List<Team>> available() {
//        return ResponseEntity.ok(teamService.getAvailableTeams());
//    }
//
//    @GetMapping("/search")
//    public ResponseEntity<List<Team>> search(@RequestParam String name) {
//        return ResponseEntity.ok(teamService.searchTeams(name));
//    }
//
//    @PostMapping("/create")
//    public ResponseEntity<?> create(
//            @RequestParam String teamName,
//            @RequestParam(required = false, defaultValue = "") String description,
//            @RequestParam String district,
//            @AuthenticationPrincipal UserDetails user) {
//        try {
//            District d;
//            try { d = District.valueOf(district.toUpperCase().trim()); }
//            catch (IllegalArgumentException e) {
//                return ResponseEntity.badRequest().body("Invalid district: " + district);
//            }
//            return ResponseEntity.ok(
//                    teamService.createTeam(user.getUsername(), teamName, description, d));
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    @PutMapping("/{id}/update")
//    public ResponseEntity<?> updateTeam(
//            @PathVariable Long id,
//            @RequestParam String teamName,
//            @RequestParam(required = false, defaultValue = "") String description,
//            @RequestParam String district,
//            @AuthenticationPrincipal UserDetails user) {
//        try {
//            Team team = teamService.getTeamById(id);
//            if (!team.getCaptain().getUsername().equals(user.getUsername()))
//                return ResponseEntity.status(403).body("Only captain can update");
//
//            District d;
//            try { d = District.valueOf(district.toUpperCase().trim()); }
//            catch (IllegalArgumentException e) {
//                return ResponseEntity.badRequest().body("Invalid district: " + district);
//            }
//
//            if (team.getCreatedAt() != null) {
//                long days = ChronoUnit.DAYS.between(
//                        team.getCreatedAt().toLocalDate(), LocalDate.now());
//                if (days < 30 && !team.getTeamName().equalsIgnoreCase(teamName))
//                    return ResponseEntity.badRequest().body(
//                            "Name locked. " + (30-days) + " day(s) remaining.");
//            }
//            if (team.getCreatedAt() == null ||
//                    ChronoUnit.DAYS.between(team.getCreatedAt().toLocalDate(), LocalDate.now()) >= 30)
//                team.setTeamName(teamName.trim());
//
//            team.setDescription(description);
//            team.setDistrict(d);
//            return ResponseEntity.ok(teamRepository.save(team));
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    @PutMapping("/{id}/availability")
//    public ResponseEntity<?> setAvailability(
//            @PathVariable Long id,
//            @RequestParam boolean available) {
//        try {
//            return ResponseEntity.ok(teamService.setAvailability(id, available));
//        }
////        catch (Exception e) {
////            return ResponseEntity.badRequest().body(e.getMessage());
////        }
//        catch (RuntimeException e) {
//            return ResponseEntity.status(404).body(e.getMessage()); // better error
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(500).body("Server error");
//        }
//    }
//
////    @PostMapping(value = "/{id}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
////    public ResponseEntity<?> uploadLogo(
////            @PathVariable Long id,
////            @RequestParam("image") MultipartFile file,
////            @AuthenticationPrincipal UserDetails user) {
////        try {
////            Team team = teamService.getTeamById(id);
////            if (!team.getCaptain().getUsername().equals(user.getUsername()))
////                return ResponseEntity.status(403).body("Only captain can upload logo");
////            team.setLogoUrl(saveTeamImage(file, "logos"));
////            return ResponseEntity.ok(teamRepository.save(team));
////        } catch (Exception e) {
////            return ResponseEntity.badRequest().body(e.getMessage());
////        }
////    }
//
//    @PostMapping(value = "/{id}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<?> uploadLogo(
//            @PathVariable Long id,
//            @RequestParam("image") MultipartFile file,
//            @AuthenticationPrincipal(expression = "username") String username) {
//
//        try {
//            Team team = teamService.getTeamById(id);
//
//            if (!team.getCaptain().getUsername().equals(username)) {
//                return ResponseEntity.status(403).body("Only captain can upload logo");
//            }
//
//            team.setLogoUrl(saveTeamImage(file, "logos"));
//            return ResponseEntity.ok(teamRepository.save(team));
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
////    @PostMapping(value = "/{id}/banner", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
////    public ResponseEntity<?> uploadBanner(
////            @PathVariable Long id,
////            @RequestParam("image") MultipartFile file,
////            @AuthenticationPrincipal UserDetails user) {
////        try {
////            Team team = teamService.getTeamById(id);
////            if (!team.getCaptain().getUsername().equals(user.getUsername()))
////                return ResponseEntity.status(403).body("Only captain can upload banner");
////            team.setBannerUrl(saveTeamImage(file, "banners"));
////            return ResponseEntity.ok(teamRepository.save(team));
////        } catch (Exception e) {
////            return ResponseEntity.badRequest().body(e.getMessage());
////        }
////    }
//
//    @PostMapping(value = "/{id}/banner", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    public ResponseEntity<?> uploadBanner(
//            @PathVariable Long id,
//            @RequestParam("image") MultipartFile file,
//            @AuthenticationPrincipal(expression = "username") String username) {
//
//        try {
//            Team team = teamService.getTeamById(id);
//
//            if (!team.getCaptain().getUsername().equals(username)) {
//                return ResponseEntity.status(403).body("Only captain can upload Banner");
//            }
//
//            team.setLogoUrl(saveTeamImage(file, "banners"));
//            return ResponseEntity.ok(teamRepository.save(team));
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<?> deleteMyTeam(
//            @PathVariable Long id,
//            @AuthenticationPrincipal UserDetails user) {
//        try {
//            Team team = teamService.getTeamById(id);
//            if (!team.getCaptain().getUsername().equals(user.getUsername()))
//                return ResponseEntity.status(403).body("Only captain can delete");
//            teamRepository.deleteById(id);
//            return ResponseEntity.ok("Team deleted successfully");
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
//
//    // ── private helper ────────────────────────────────────
//    private String saveTeamImage(MultipartFile file, String sub) throws IOException {
//        String orig = file.getOriginalFilename();
//        String ext  = (orig != null && orig.contains("."))
//                ? orig.substring(orig.lastIndexOf('.')) : ".jpg";
//        String name = UUID.randomUUID() + ext;
//        Path   dir  = Paths.get("uploads/teams/" + sub + "/");
//        Files.createDirectories(dir);
//        Files.copy(file.getInputStream(), dir.resolve(name),
//                StandardCopyOption.REPLACE_EXISTING);
//        return "uploads/teams/" + sub + "/" + name;
//    }
//}

package com.matchfinder.controller;

import com.matchfinder.entity.*;
import com.matchfinder.repository.TeamRepository;
import com.matchfinder.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService    teamService;
    private final TeamRepository teamRepository;

    @GetMapping
    public ResponseEntity<List<Team>> getAll() {
        return ResponseEntity.ok(teamService.getAllTeams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Team> getById(@PathVariable Long id) {
        return ResponseEntity.ok(teamService.getTeamById(id));
    }

    @GetMapping("/district/{district}")
    public ResponseEntity<List<Team>> byDistrict(@PathVariable String district) {
        try {
            District d = District.valueOf(district.toUpperCase());
            return ResponseEntity.ok(teamService.getTeamsByDistrict(d));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/available")
    public ResponseEntity<List<Team>> available() {
        return ResponseEntity.ok(teamService.getAvailableTeams());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Team>> search(@RequestParam String name) {
        return ResponseEntity.ok(teamService.searchTeams(name));
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(
            @RequestParam String teamName,
            @RequestParam(required = false, defaultValue = "") String description,
            @RequestParam String district,
            @AuthenticationPrincipal UserDetails user) {
        try {
            District d;
            try { d = District.valueOf(district.toUpperCase().trim()); }
            catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid district: " + district);
            }
            return ResponseEntity.ok(
                    teamService.createTeam(user.getUsername(), teamName, description, d));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<?> updateTeam(
            @PathVariable Long id,
            @RequestParam String teamName,
            @RequestParam(required = false, defaultValue = "") String description,
            @RequestParam String district,
            @AuthenticationPrincipal UserDetails user) {
        try {
            Team team = teamService.getTeamById(id);
            if (!team.getCaptain().getUsername().equals(user.getUsername()))
                return ResponseEntity.status(403).body("Only captain can update");

            District d;
            try { d = District.valueOf(district.toUpperCase().trim()); }
            catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Invalid district: " + district);
            }

            if (team.getCreatedAt() != null) {
                long days = ChronoUnit.DAYS.between(
                        team.getCreatedAt().toLocalDate(), LocalDate.now());
                if (days < 30 && !team.getTeamName().equalsIgnoreCase(teamName))
                    return ResponseEntity.badRequest().body(
                            "Name locked. " + (30-days) + " day(s) remaining.");
            }
            if (team.getCreatedAt() == null ||
                    ChronoUnit.DAYS.between(team.getCreatedAt().toLocalDate(), LocalDate.now()) >= 30)
                team.setTeamName(teamName.trim());

            team.setDescription(description);
            team.setDistrict(d);
            return ResponseEntity.ok(teamRepository.save(team));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<?> setAvailability(
            @PathVariable Long id,
            @RequestParam boolean available) {
        try {
            return ResponseEntity.ok(teamService.setAvailability(id, available));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/{id}/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadLogo(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile file,
            @AuthenticationPrincipal UserDetails user) {
        try {
            Team team = teamService.getTeamById(id);
            team.getPlayers().size(); // 🔥 VERY IMPORTANT
            if (!team.getCaptain().getUsername().equals(user.getUsername()))
                return ResponseEntity.status(403).body("Only captain can upload logo");
            team.setLogoUrl(saveTeamImage(file, "logos"));
            return ResponseEntity.ok(teamRepository.save(team));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/{id}/banner", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadBanner(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile file,
            @AuthenticationPrincipal UserDetails user) {
        try {
            Team team = teamService.getTeamById(id);
            team.getPlayers().size();
            if (!team.getCaptain().getUsername().equals(user.getUsername()))
                return ResponseEntity.status(403).body("Only captain can upload banner");
            team.setBannerUrl(saveTeamImage(file, "banners"));
            return ResponseEntity.ok(teamRepository.save(team));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMyTeam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        try {
            Team team = teamService.getTeamById(id);
            if (!team.getCaptain().getUsername().equals(user.getUsername()))
                return ResponseEntity.status(403).body("Only captain can delete");
            teamRepository.deleteById(id);
            return ResponseEntity.ok("Team deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── private helper ────────────────────────────────────
    private String saveTeamImage(MultipartFile file, String sub) throws IOException {
        String orig = file.getOriginalFilename();
        String ext  = (orig != null && orig.contains("."))
                ? orig.substring(orig.lastIndexOf('.')) : ".jpg";
        String name = UUID.randomUUID() + ext;
        Path   dir  = Paths.get("uploads/teams/" + sub + "/");
        Files.createDirectories(dir);
        Files.copy(file.getInputStream(), dir.resolve(name),
                StandardCopyOption.REPLACE_EXISTING);
        return "uploads/teams/" + sub + "/" + name;
    }
}