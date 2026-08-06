package com.assignment.shortener.agent;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ValidationService {
    public Result validate(String candidate) {
        List<String> checks = new ArrayList<>();
        boolean ok = true;
        if (candidate == null || candidate.isBlank()) {
            ok = false;
            checks.add("candidate output is empty");
        } else {
            checks.add("candidate output captured");
            if (candidate.toLowerCase().contains("api_key") || candidate.toLowerCase().contains("password=")) {
                ok = false;
                checks.add("possible secret detected");
            } else
                checks.add("no obvious secret pattern detected");
            checks.add("human code review still required");
        }
        return new Result(ok, String.join("; ", checks));
    }

    public record Result(boolean passed, String evidence) {
    }
}
