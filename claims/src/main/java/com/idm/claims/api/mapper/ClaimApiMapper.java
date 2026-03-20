package com.idm.claims.api.mapper;

import com.idm.claims.domain.model.Claim;
import com.idm.claims.generated.model.ClaimRequest;
import com.idm.claims.generated.model.ClaimResponse;
import com.idm.claims.generated.model.ClaimStatus;
import com.idm.claims.generated.model.ClaimType;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;

@Component
public class ClaimApiMapper {

    public ClaimResponse toResponse(Claim claim) {
        ClaimResponse response = new ClaimResponse();
        response.setId(claim.id());
        response.setPolicyId(claim.policyId());
        response.setType(ClaimType.fromValue(claim.type()));
        response.setDescription(claim.description());
        response.setIncidentDate(claim.incidentDate());
        response.setStatus(ClaimStatus.fromValue(claim.status()));
        response.setCreatedAt(claim.createdAt().atOffset(ZoneOffset.UTC));
        return response;
    }

    public Long policyId(ClaimRequest request) {
        return request.getPolicyId();
    }

    public String type(ClaimRequest request) {
        return request.getType().getValue();
    }

    public String description(ClaimRequest request) {
        return request.getDescription();
    }

    public java.time.LocalDate incidentDate(ClaimRequest request) {
        return request.getIncidentDate();
    }
}
