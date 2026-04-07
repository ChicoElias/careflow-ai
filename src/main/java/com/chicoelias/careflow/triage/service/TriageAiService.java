package com.chicoelias.careflow.triage.service;

import com.chicoelias.careflow.request.model.RequestCategory;
import com.chicoelias.careflow.triage.dto.TriageAnalysisResponse;

public interface TriageAiService {

    TriageAnalysisResponse analyze(RequestCategory category, String title, String description);
}
