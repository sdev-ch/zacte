# Research foundations — attention sovereignty and chosen entertainment

Last reviewed: 2027-01-01. Curated evidence review, not a systematic review or clinical evaluation of Zacte. This documentation belongs in GitHub, not in the narrative landing page. [French version](ATTENTION.fr.md) · [Evaluation protocol](EVALUATION.md).

## Founding principle

**Zacte does not seek to maximize time spent in its applications, but to maximize the value of the time users choose to spend there.**

Value is defined by the person, not by an engagement algorithm. Long, deliberately chosen entertainment is compatible with this principle. Short sessions are not inherently better. Zacte provides tools rather than prescribing a lifestyle.

## Evidence register

| ID / publication | Design and findings | Limitations | Implication for Zacte |
| --- | --- | --- | --- |
| R01 — Stothart, Mitchum & Yehnert (2015), [The attentional cost of receiving a cell phone notification](https://doi.org/10.1037/xhp0000100), JEP:HPP 41(4), 893–897 | Controlled attention task: notifications disrupted performance even without direct phone interaction. | Laboratory task, short-term effects; not entertainment or a measure of chronic stress. | Do not inject irrelevant notifications during listening, watching or selection. |
| R02 — Fitz et al. (2019), [Batching smartphone notifications can improve well-being](https://doi.org/10.1016/j.chb.2019.07.016), Computers in Human Behavior 101, 84–94 | Randomized field experiment, N=237. Participants receiving batches three times daily reported improved attention, mood and control on several measures. Complete suppression was associated with greater anxiety and fear of missing out. | Short intervention, recruited online, several self-reported outcomes; not proof that a particular schedule works for everyone. | Content updates on demand; optional user-chosen reminders rather than compulsory alerts or blanket suppression. |
| R03 — [Effects of task interruptions caused by notifications from communication applications on strain and performance](https://doi.org/10.1002/1348-9585.12408) (2023), Journal of Occupational Health 65, e12408 | Field experiment, N=247, one-day intervention, 124 instructed to disable alerts. Reduced interruptions were associated with beneficial performance and strain outcomes; fear of missing out and telepressure mattered. | One day; work/study context; heterogeneous responses. | Preserve useful operational alerts; do not claim that turning everything off reduces stress universally. |
| R04 — [Dealing with information overload: a comprehensive review](https://doi.org/10.3389/fpsyg.2023.1122200) (2023), Frontiers in Psychology | Systematic literature review of interventions addressing overload, particularly in workplaces. Notes insufficient robust empirical evidence for many specific interventions. | Diverse measures and populations; workplace rather than leisure; no evaluation of Zacte. | Finite personal libraries and progressive disclosure are testable design hypotheses, not established therapeutic interventions. |
| R05 — Rosenholtz, Li & Nakano (2007), [Measuring visual clutter](https://doi.org/10.1167/7.2.17), Journal of Vision 7(2):17 | Tested image-based measures of clutter; relates them to visual search performance in complex displays. | Correlation with search tasks does not establish a health benefit or mandate monochrome. | Audit visual hierarchy, spacing, contrast, recognizability, search time and errors. Never hide essential controls merely to simplify appearance. |
| R06 — Lyngs et al. (2022), [The Goldilocks level of support](https://doi.org/10.1016/j.ijhcs.2022.102869), International Journal of Human-Computer Studies | Analysis of 334 self-control tools and 1,529 sampled reviews. Users described a preference for personalized, sufficiently helpful support without excessive coercion. | Observational review data; self-selection and reporting bias; ratings do not establish causal effectiveness. | Controls must be optional, reversible and adaptable. No forced digital detox, guilt or obligatory time limits. |
| R07 — Pielot & Rello (2017), [Productive, Anxious, Lonely — 24 Hours Without Push Notifications](https://arxiv.org/abs/1612.02314), MobileHCI | 30 volunteers disabled alerts for 24 hours. Some described greater focus and productivity, others anxiety over responsiveness and missed communication. | Small volunteer sample, brief intervention; not evidence for long-term effects. Linked preprint. | Distinguish optional content alerts from necessary security and communication; respect individual preferences. |

## From evidence to engineering

- ATT-01: No product-added advertising, engagement badges, artificial urgency, unsolicited new-content push alerts or imposed infinite recommendations.
- ATT-02: Explicitly selected sources and finite personal libraries; RSS refresh on demand in current scope. Optional future subscriptions/reminders require explicit consent and easy revocation.
- ATT-03: Keep pause, stop, skip, exit and source removal easy to locate. No penalty for leaving. Never treat longer sessions as success by themselves.
- ATT-04: Reduce extraneous visual information without sacrificing accessibility, semantics or control discoverability. Test mobile, TV, desktop, keyboard, touch, RTL and reduced motion.
- ATT-05: Preserve actionable security, connection, playback and user-requested notices. Do not suppress other applications' notifications without authorization; external platforms retain their own behavior.
- ATT-06: Personal and family choice, not coercion or surveillance. Kids/Junior are future research directions, not 0.1.5 features. No claim of effects in children based on adult studies.
- ATT-07: Minimize data collection. Evaluation is voluntary and local-first where feasible; no background attention telemetry. Avoid metrics that incentivize retention over the user's goal.

## Boundaries

These studies support investigating design choices; they do not demonstrate that Zacte improves cognition, reduces clinical stress, prevents addiction or produces long-term health outcomes. Digital overload is a contextual description, not a diagnosis. No percentage improvement may be advertised without product-specific evidence. See [evaluation protocol](EVALUATION.md).

## Maintaining the register

Record DOI, publication year, study design, population, comparator, outcomes, uncertainty, conflicts of interest where documented, relevance and contrary findings. Verify publisher links and corrections/retractions before relying on a paper. Do not equate a preprint, review, experiment and marketing report. The current search was targeted, not exhaustive; formal risk-of-bias assessment remains open. Contributions and negative results are welcome.
