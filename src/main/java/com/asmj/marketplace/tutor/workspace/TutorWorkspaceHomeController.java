package com.asmj.marketplace.tutor.workspace;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Public entry point for the standalone ASMJ Tutor Workspace product shell. */
@Controller
public class TutorWorkspaceHomeController {
    @GetMapping({"/", "/tutor-workspace"})
    public String home() {
        return "tutor-workspace/home";
    }
}
