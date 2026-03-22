# Phase 3 Sprint 12 - PM Report Template
Use this form to provide your project manager report.

<!-- PM: When editing this template for your submission, you may remove this section -->
## Instructions
Be as thorough and complete as possible, while being brief/concise. Please give detailed answers.

Submit one report per team. This should be submitted by the designated PM, except in approved circumstances. The report should be created as a markdown file (and converted to pdf if required).

In addition to uploading to coursesite, version control this in the `main` branch under the `docs` folder.

## Team Information

### Team Information:

* Number: 14
* Name: Skibitihawks
* Mentor: <Colin jacobs, cbj225lehigh.edu>
* Weekly live & synchronous meeting:
    * without mentor: Sundays through zoom
    * with mentor: his office hours on wednesdays @8, aswell as recitation on mondays

### Team Roles:

* Project Manger: <Enas Salloum, ens227@lehigh.edu>, <Zachary Treichler, zdt227@lehigh.edu>
    * Has this changed from last week (if so, why)? No
* Backend developer: <Yuwei Zhou, yuz327@lehigh.edu>
* Admin developer: <Kerrick Truong, ket327@lehigh.edu>
* Web developer: <Marina Falzone, mjf326@lehigh.edu>
* Mobile developer: <name, uid@lehigh.edu> *MADE OPTIONAL THIS SPRINT*

### Essential links for this project:

* Team's Dokku URL(s)
    * <N/A>
* Team's software repo (bitbucket)
    * <https://bitbucket.org/ews2111/cse216_sp25_team_14/src/main/>
* Team's Jira board
    * <https://lehigh-csb.atlassian.net/jira/software/projects/TUT/boards/1>

## General questions

1. Did the PM for this week submit this report (If not, why not?)?  
yes

2. Has the team been gathering for a weekly, in-person meeting(s)? If not, why not?  
yes

3. Summarize how well the team met the requirements of this sprint.  
The team met during recitation as well as our mentor's office hours and discussed virtually when completing this sprint. Our adminCLI made significant progress and was the strongest component this sprint. Unfortunately, backend had a lot of issues getting functionality to work, which caused delays for both frontend and the overall integration. Web was blocked due to backend problems but still attempted to keep UI up to date. This sprint we tried to focus more on testing and debugging what we had, but many key backend endpoints weren’t fully usable yet. Overall, we pushed hard but didn’t reach all our goals.

4. Report on each member's progress (sprint and phase activity completion) – "what is the status?"  
- **Kerrick (Admin)**: Completed and tested most of the core AdminCLI functionality. He was very responsive, committed regularly, and contributed to team conversations. Solid work.  
- **Yuwei (Backend)**: Faced a lot of trouble getting backend endpoints to work fully. Attempted to troubleshoot but backend was not stable enough by sprint deadline. 
- **Marina (Web)**: Kept working on UI even though she was blocked by broken backend endpoints. Helped debug and worked with what was available. Didn’t get to implement links/files because backend wasn’t ready.  
- **Zachary (Co-PM)**: Helped with organization, tracked Jira, and handled documentation. Also supported the admin and backend tasks.

5. Summary of "code review" during which each team member discussed and showed their progress – "how did you confirm the status?"  
We had informal code review sessions during recitation and via Zoom throughout the week. Each member explained their progress and showed their commits. We all checked Bitbucket history and commented on PRs where applicable. Some discussions were async on Slack. We also reviewed each other's Jira tickets before moving them.

6. What did you do to encourage the team to be working on phase activities "sooner rather than later"?  
We posted reminders right after recitation, pushed tasks into Jira early, and broke things into smaller parts. We also encouraged async work on Slack and nudged people when things were going stale.

7. What did you do to encourage the team to help one another?  
We encouraged pairing up when someone got stuck (especially backend and web), and reminded each other to check PRs and Jira statuses. We also praised people in Slack when they made progress, which kept morale up.

8. How well is the team communicating?  
We are still relying on Slack. Most conversations are still task-related, Communication delays happened mostly when people got stuck and didn’t reach out right away. We tried to nudge those teammates and encourage them to ask for help sooner.

9. Discuss expectations the team has set for one another, if any. Please highlight any changes from last week.  
We expect regular Slack check-ins and Jira ticket updates. We’re trying to make better use of pull requests and review each other’s work more seriously. We all agreed that even small progress is better than no updates, and we tried to reduce stress by focusing on helping each other finish instead of blaming.

10. If anything was especially challenging or unclear, please make sure this is [1] itemized, [2] briefly described, [3] its status reported (resolved or unresolved), and [4] includes critical steps taken to find resolution.  
  
- **Challenge: Pulling in working backend data to Web**  
  * Status: Unresolved  
  * Description: Marina couldn’t implement links/files fully because the backend didn’t return usable responses  
  * Critical steps taken: We added stubs, reviewed backend endpoints, and logged test output in Slack

## Project Management  
Self-evaluation of PM performance

0. When did your team meet with your mentor, and for how long?  
We met with Colin during his Wednesday office hours and also spoke briefly during Monday recitation. Total time was around 40 minutes across both.

1. Describe your use of Jira. Did you have too much detail? Too little? Just enough? Did you implement policies around its use (if so, what were they?)?  
We kept Jira updated after meetings and split tasks into manageable subtasks. Could’ve been more detailed with dependencies, but overall it helped us track progress. Our policy is to tag your name on what you own and move tickets actively.

2. How did you conduct team meetings? How did your team interact outside of these meetings?  
We had live discussions during recitation, mentor meetings, and zoom calls (especially between frontend and backend). Outside meetings we primarily used Slack and Bitbucket PRs.

3. What techniques (daily check-ins/scrums, team programming, timelines, Jira use, slack use, group design exercises) did you use to mitigate risk? Highlight any changes from last week.  
We tried doing mini check-ins on Slack mid-week, and we emphasized smaller tasks with checklists on Jira. We also made sure backend and frontend worked together on Zoom to test integration early on.

4. Describe any difficulties you faced in managing the interactions among your teammates. Were there any team issues that arose? If not, what do you believe is keeping things so constructive?  
Main issue was delays in backend causing blockers. This led to some frustration, but we addressed it calmly. Everyone stayed constructive, and people were understanding that this sprint was just harder. Good vibes overall.

5. What is your biggest concern as you think ahead to the next sprint?  
Getting the backend to a usable state so Web and Admin can fully integrate and test. If that doesn’t happen, it’ll be tough to meet final deliverables.

6. Describe the most significant obstacle or difficulty your team faced.  
Backend and file linking setup was the biggest blocker. Without it, the rest of the components couldn’t fully work together.

7. What might you suggest the team or the next PM \"start\", \"stop\", or \"continue\" doing in the next sprint?  
* Start: Doing more peer debugging sessions and Slack standups  
* Stop: Waiting on blockers without creating fallback paths or mock data  
* Continue: Supporting each other positively and making sure we’re aligned each week

8. How well did you estimate time during the early part of the sprint? How did your time estimates change as the sprint progressed?  
We underestimated how long it would take to get file features working. We thought we’d be unblocked by mid-sprint but things dragged. Toward the end we shifted focus to admin/debug/testing.

9. What aspects of the project would cause concern for your customer right now, if any?  
Our backend isn’t in a fully usable state, so from a customer view the integration is incomplete. The front-end doesn’t reflect the file/link functionality expected, which would be concerning until backend is fixed.
