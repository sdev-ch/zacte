# Zacte — Dossier de financement préparatoire
**THE END OF ENDLESS. / THE RIGHT TO ZAP.**  
AIO · Ingénierie humaine assistée par IA · Open source · Genève, Suisse  
Version de travail, 30 décembre 2026 — aucune demande déposée, aucun financement acquis.

## 1. Résumé exécutif
Zacte développe un environnement multimédia open source qui favorise l’initiative de l’utilisateur : accéder directement à ses médias, choisir un écran, zapper, arrêter. La proposition est une réponse d’ingénierie au défi de l’économie de l’attention, complémentaire à l’éducation, à la prévention et à la régulation. Elle ne vise ni à interdire le divertissement, ni à combattre les plateformes, la publicité ou la rémunération des créateurs. Le temps, l’énergie et l’attention préservés restent à la disposition de chacun : relations sociales, famille, apprentissage, travail, création ou repos.

## 2. Problème et fondement documentaire
La sélection d’une chaîne choisie et le parcours dans un fil algorithmique sans limite visible ne sollicitent pas l’utilisateur de la même façon. Le premier modèle peut offrir des transitions délibérées et des points d’arrêt ; le second peut prolonger l’exposition sans décision explicite de poursuivre. L’analyse d’Emmanuel Carré (The Conversation) constitue un cadre conceptuel, non une expérience clinique. Une recherche CHI sur 48 participants indique que certaines interventions sur le défilement et l’autoplay réduisent des comportements compulsifs, mais peuvent détériorer l’expérience et avoir des effets limités ou négatifs sur le sentiment de contrôle. Une autre étude CHI, sur sept jours et 72 participants, souligne le rôle du contexte dans l’efficacité des interventions. Les effets ne sont donc ni universels ni démontrés pour Zacte.
Le contrôle européen de 399 boutiques en ligne publié en 2023 a identifié 148 sites comportant des pratiques potentiellement manipulatrices dans les catégories examinées. Il illustre le problème général des architectures de choix ; ce chiffre ne mesure pas l’addiction ni la prévalence du scrolling.
Références : [Carré, The Conversation](https://doi.org/10.64628/AAK.vvucgh5gp) ; [vidéo éditoriale](https://www.youtube.com/shorts/W3J7TD4dAu4) ; [CHI 2026 — Effects of Adding Friction](https://hcirxiv.org/2026.chi.1409/) ; [CHI 2025 — Scrolling in the Deep](https://hcirxiv.org/2025.chi.104/) ; [Commission européenne, Sweeps](https://commission.europa.eu/topics/consumers/consumer-rights-and-complaints/enforcement-consumer-protection/sweeps_en).

## 3. Solution et différenciation à démontrer
- Player autonome : TV/IPTV, radio, vidéo, médias personnels, guide, sélection bornée ; selon la compatibilité des sources.
- Browser indépendant : navigation, contrôle optionnel et réversible des nuisances, accès aux médias compatibles.
- Remote : téléphone utilisable comme télécommande d’un écran choisi, plutôt que comme passage obligé du divertissement.
- Connect : liaison locale authentifiée et appairage consenti entre appareils.
- UX spécifique : TV clavier/télécommande, Mobile tactile/gestes, Desktop clavier/souris, Web sans installation. Identité visuelle commune, moteur partagé, parcours différents.
- Pas de publicité ajoutée par Zacte, de fil infini imposé, de vente de l’attention ou des données personnelles. Aucun contournement de DRM, aucun catalogue de droits fourni.
La différenciation réside dans l’intégration de ces choix, et non dans la prétention que le lecteur multimédia, le zapping ou les filtres sont des inventions inédites. Benchmark à réaliser face à VLC, Kodi, lecteurs IPTV, navigateurs et outils de bien-être numérique : accès direct, ergonomie, confidentialité, interconnexion et points d’arrêt.

## 4. Maturité et preuves
La 0.1.5 est une preview de développement ; le code, les artefacts et les résultats CI sont traçables. Au 30 décembre, le run 52700993206 a des succès pour compilations Android, suite Web, Windows, Remote, Browser émulateurs et transmission contrôlée ; le test Player TV reste en cours au moment de la rédaction. Publication unifiée, essais physiques, audit final et Browser Windows Gecko non confirmés. Aucun chiffre d’utilisateurs, de revenu, de marché ou d’impact clinique n’est revendiqué.
[Dépôt](https://github.com/sdev-ch/zacte) · [validation de référence](https://github.com/sdev-ch/zacte/actions/runs/52700993206) · [critères d’acceptation](ACCEPTANCE-0.1.5.md).

## 5. Programme de preuve proposé (6 mois, hypothèse)
M1–2 : stabiliser et publier la preview ; tester installation et navigation sur matériel réel, lecture et interconnexion ; audit sécurité et dépendances, vérification des licences et des droits.
M3–4 : étude formative avec 12–20 adultes volontaires, observation des parcours, entretiens, corrections. Comparer une interface à liste délimitée avec un prototype de flux continu sur des contenus équivalents et licites. Mesurer accès direct, qualité de sortie, perception du contrôle, satisfaction ; ne pas chercher à augmenter le temps passé.
M5–6 : pilote volontaire de 30–60 adultes, idéalement avec partenaire de recherche HCI ; protocole et critères définis avant collecte, analyse des abandons et limites, consentement révocable, données minimisées, résultats agrégés. Les mineurs ne sont pas inclus dans le pilote initial.
Hypothèses à tester : réduction des étapes inutiles et des continuations non souhaitées, sortie plus prévisible, contrôle perçu sans dégradation importante de la satisfaction. Aucune promesse thérapeutique.

## 6. Indicateurs et seuils proposés
- Réussite de tâches directes ≥90 % sur les scénarios contrôlés, cible à confirmer.
- Arrêt explicite et sortie sans continuation imposée : 100 % des scénarios de recette prévus.
- Aucun flux de télémétrie d’engagement ou de publicité ajouté dans le périmètre audité.
- Mesurer temps et nombre d’actions nécessaires pour atteindre un média, écart entre durée voulue et observée lors d’une tâche volontaire, sentiment de contrôle (échelle choisie avec partenaire), facilité perçue et satisfaction.
Les cibles ne sont pas des résultats. Définir taille d’échantillon et méthode statistique avec un partenaire ; une étude pilote ne prouve pas un effet populationnel.

## 7. Modèle économique à explorer
Logiciels de base accessibles gratuitement et open source. Hypothèses : Zacte Box (matériel), installation/support optionnels, intégrations et prestations B2B, mécénat et partenariats de recherche. Valider demande, coût de revient, marge, maintenance, conformité et obligations des licences. Aucune recette prévisionnelle présentée comme acquise. Aucun financement par vente d’attention ou de données.

## 8. Budget indicatif de validation — CHF, à chiffrer par devis
Scénario illustratif : 6 mois, 75 000 CHF au total. Ingénierie et UX 35 000 ; QA et appareils 10 000 ; recherche utilisateur 12 000 ; sécurité et conformité 10 000 ; documentation et distribution 5 000 ; réserve 3 000. Total 75 000. Les contributions du porteur et le temps de travail doivent être établis ; montant demandé et cofinancement non arrêtés. Budget hors industrialisation d’une box. Distinguer rémunération du travail, frais réels, prestations et éventuel apport en nature selon le programme choisi.

## 9. Parcours de financement et critères
FONGIT Innovation Initiation : premier contact pertinent à Genève pour structuration, réduction des risques, validation du marché et pitch. [Soutien](https://www.fongit.ch/fr/startup-support) · [candidature](https://www.fongit.ch/fr/apply).
FIF Digital / Impact : examiner adéquation, statut juridique, potentiel d’innovation, contributions de tiers et critères ESG ; ne pas présumer d’éligibilité. [FIF](https://www.fongit.ch/fr/fif) · [Digital](https://www.fongit.ch/fif-digital) · [Impact](https://www.fongit.ch/fif-impact).
Innosuisse : envisager un projet d’innovation scientifiquement fondé, avec évaluation de la nouveauté, besoins du marché, capacité de financement et éventuel partenaire scientifique. [Projets start-up](https://www.innosuisse.admin.ch/fr/projets-dinnovation-pour-start-up).
Aucun partenariat ou accord avec ces organismes ni les auteurs cités n’est établi.

## 10. Pièces à préparer avant dépôt
CV et rôle du porteur, statut juridique et gouvernance, disponibilité, licence et inventaire des dépendances, démo physique avec APK distincts, capture réelle et preuve de distribution, benchmark, premiers entretiens utilisateurs, protocole, budget détaillé/devis, plan de financement et calendrier. Préparer un pitch deck de 8–10 slides et une demande adaptée à chaque organisme. Ne pas utiliser la vidéo d’un tiers comme publicité ou laisser entendre une approbation ; la citer comme ressource externe.
