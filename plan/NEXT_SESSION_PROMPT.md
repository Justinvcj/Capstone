# Prompt for a new chat (any model)

Open a new chat in this folder, paste the block below, and change only `N`.

```
You are continuing the CollabSpace Java 25 + MySQL 8.4 capstone in this folder.
Before doing anything, read in this order: CLAUDE.md (or AGENTS.md), docs/HANDOVER.md, plan/Day-NN.md for the day below, docs/CONSTRAINTS.md. Read docs/ARCHITECTURE.md and docs/MODELS.md when the day touches code or SQL.

Task: execute Day N (replace N, e.g. Day 2 → plan/Day-02.md).

Rules:
- Follow the "Execute Day N" protocol in CLAUDE.md exactly, step by step. Do only what the day file's "Agent does" section lists; nothing from future days.
- If a "Before you start" item isn't met (tool missing, earlier day not done), stop and tell me what to do manually.
- Run every command in the day's "Verify" section and show me the real output. Never say something works without running it. If something fails, fix it or log it in docs/BUGS.md.
- Never break docs/CONSTRAINTS.md: keep the table, column, method and exception names exactly as spec'd; no SQL outside dao/util; never commit db.properties or passwords.
- Before finishing, update docs/HANDOVER.md, docs/CHECKLIST.md and docs/DIFFS.md, and append the Day N section to LEARNING.md using the template at the bottom of that file (plain English, snippets from our own code, viva Q&A with answers, a 10-min exercise). This is mandatory.
- Commit with the message from the day file, ending with the Co-Authored-By line. Ask me before pushing or tagging.
- Finish with: what you did, the verification results, my manual to-dos for today, and where today's section starts in LEARNING.md.
If anything in the plan is unclear or conflicts with the docs, ask me instead of guessing.
```

**Use a stronger model (or review closely) on:** Day 16 (OT merge), Day 18 (real-time pipeline), Day 19 (tests incl. the 300 ms latency check), Day 20 (JDBC).
