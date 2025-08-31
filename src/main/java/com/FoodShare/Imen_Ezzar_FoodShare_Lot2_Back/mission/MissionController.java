package com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.mission;

import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.common.PageResponse;
import com.FoodShare.Imen_Ezzar_FoodShare_Lot2_Back.user.User;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/missions")
@AllArgsConstructor
@Tag(name = "Mission")
public class MissionController {

     MissionService missionService;



    @PostMapping
    public ResponseEntity<MissionResponse> createMission(@Valid @RequestBody MissionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missionService.create(request));
    }


    @PutMapping("/{id}")
    public ResponseEntity<MissionResponse> updateMission(@PathVariable Integer id,
                                                         @Valid @RequestBody MissionRequest request) {
        return ResponseEntity.ok(missionService.update(id, request));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMission(@PathVariable Integer id) {
        missionService.delete(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}")
    public ResponseEntity<MissionResponse> getMissionById(@PathVariable Integer id) {
        return ResponseEntity.ok(missionService.getById(id));
    }


    @GetMapping
    public ResponseEntity<PageResponse<MissionResponse>> getMissions(
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(missionService.findAllMissionByTitle(title, page, size));
    }


    @GetMapping("/all")
    public ResponseEntity<List<MissionResponse>> getAllMissions() {
        return ResponseEntity.ok(missionService.findAll());
    }


    @PutMapping("/{missionId}/complete")
    public ResponseEntity<MissionResponse> completeMission(@PathVariable Integer missionId) {
        return ResponseEntity.ok(missionService.completeMission(missionId));
    }


    @PutMapping("/{missionId}/accept")
    public ResponseEntity<MissionResponse> acceptMission(@PathVariable Integer missionId) {
        return ResponseEntity.ok(missionService.accepteMission(missionId));
    }
    @PutMapping("/{missionId}/desaccept")
    public ResponseEntity<MissionResponse> desacceptMission(@PathVariable Integer missionId) {
        return ResponseEntity.ok(missionService.desaccepteMission(missionId));
    }

    @PutMapping("/{missionId}/assign/{userId}")
    public ResponseEntity<MissionResponse> assignUser(@PathVariable Integer missionId,
                                                      @PathVariable Integer userId) {
        return ResponseEntity.ok(missionService.assignUser(missionId, userId));
    }


    @PutMapping("/{missionId}/unassign")
    public ResponseEntity<MissionResponse> unassignUser(@PathVariable Integer missionId) {
        return ResponseEntity.ok(missionService.unassignUser(missionId));
    }


    @GetMapping("/user/pending")
    public ResponseEntity<PageResponse<MissionResponse>> getPendingMissions(
            Authentication connectedUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = ((User) connectedUser.getPrincipal());
        return ResponseEntity.ok(missionService.getPendingMissions(user.getId(), page, size));
    }


    @GetMapping("/user/progress-completed")
    public ResponseEntity<PageResponse<MissionResponse>> getInProgressOrCompletedMissions(
            Authentication connectedUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = ((User) connectedUser.getPrincipal());
        return ResponseEntity.ok(missionService.getInProgressOrCompletedMissions(user.getId(), page, size));
    }
}

