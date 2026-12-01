package com.chubb.claims.api;

import com.chubb.claims.api.dto.*;
import com.chubb.claims.domain.*;
import com.chubb.claims.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ClaimController
{
    private final ClaimService service;
    public ClaimController(ClaimService service)
    {
        this.service = service;
    }

    @PostMapping("/claims")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse create(@Valid @RequestBody CreateClaimRequest request)
    {
        return service.create(request);
    }

    @GetMapping("/claims")
    public List<ClaimResponse> list(@RequestParam(required = false) Long claimantId,
                                    @RequestParam(required = false) Long officerId,
                                    @RequestParam(required = false) ClaimStatus status)
    {
        return service.list(claimantId, officerId, status);
    }

    @GetMapping("/claims/{id}")
    public ClaimResponse get(@PathVariable Long id)
    {
        return service.get(id);
    }

    @GetMapping("/claims/track/{claimNumber}")
    public ClaimResponse track(@PathVariable String claimNumber)
    {
        return service.track(claimNumber);
    }

    @PostMapping("/claims/{id}/assign")
    public ClaimResponse assign(@PathVariable Long id, @Valid @RequestBody AssignClaimRequest request)
    {
        return service.assign(id, request);
    }

    @PostMapping("/claims/{id}/start-review")
    public ClaimResponse startReview(@PathVariable Long id, @Valid @RequestBody ActionRequest request)
    {
        return service.startReview(id, request);
    }

    @PostMapping("/claims/{id}/request-info")
    public ClaimResponse requestInfo(@PathVariable Long id, @Valid @RequestBody ActionRequest request)
    {
        return service.requestInfo(id, request);
    }

    @PostMapping("/claims/{id}/provide-info")
    public ClaimResponse provideInfo(@PathVariable Long id, @Valid @RequestBody ProvideInfoRequest request)
    {
        return service.provideInfo(id, request);
    }

    @PostMapping("/claims/{id}/approve")
    public ClaimResponse approve(@PathVariable Long id, @Valid @RequestBody DecisionRequest request)
    {
        return service.decide(id, request, true);
    }

    @PostMapping("/claims/{id}/reject")
    public ClaimResponse reject(@PathVariable Long id, @Valid @RequestBody DecisionRequest request)
    {
        return service.decide(id, request, false);
    }

    @PostMapping("/claims/{id}/settle")
    public ClaimResponse settle(@PathVariable Long id, @Valid @RequestBody ActionRequest request)
    {
        return service.settle(id, request);
    }

    @GetMapping("/claims/{id}/history")
    public List<ClaimStatusHistory> history(@PathVariable Long id)
    {
        return service.history(id);
    }

    @GetMapping("/claims/{id}/comments")
    public List<ClaimComment> comments(@PathVariable Long id)
    {
        return service.comments(id);
    }

    @GetMapping("/dashboard/manager")
    public ManagerDashboardResponse dashboard()
    {
        return service.dashboard();
    }
}
