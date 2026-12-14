name-gen, a version name generator
==================================

**Version 0.5.0 (nimipäivän nimitys)**
* Name of the day — the same name for everyone, every day (seeded by the date): `GET /api/name-of-the-day`
* Alliteration mode — adjective and noun start with the same letter: `GET /api/name/alliterate` (optionally `/api/name/alliterate/:max-len`)
* Animal photos — names come with a thumbnail from the Finnish Wikipedia (JSON field `photo`, and on the HTML page)
* Stats — `GET /api/stats` counts generated names and remembers the longest one

**Version 0.3.1 (rela ilves)**
* Ability to limit the length of the generated name via the route /:max-len 
 * e.g. localhost:3000/9 will yield names no longer than nine characters 
 * The parameter must be larger than 6 since there are no shorter names at the moment (parameters less than 7 are ignored)


**Version 0.3.0 (nelikymppinen mustajättiläisorava)**

* A lot more animals (in Finnish), mostly mammals
* Adjectives link to Wiktionary, nouns to Wikipedia (Finnish ones)

**Version 0.2.0 (ahdasmielinen lammas)**

* Internal tools for scraping words off lists on web pages
* A bit larger Finnish vocabulary

**Version 0.1.0 (raunchy tiger)**

initial version

usage
=====

`lein ring server`

JSON API
========

* `GET /api/health` — liveness check
* `GET /api/stats` — names generated so far, plus the longest one
* `GET /api/name` — a random name as JSON
* `GET /api/name/:max-len` — a random name no longer than :max-len characters
  (must be greater than 6, otherwise 400 is returned)
* `GET /api/name/alliterate` — adjective and noun starting with the same letter
* `GET /api/name/alliterate/:max-len` — alliterative and length-limited
* `GET /api/name-of-the-day` — the deterministic name of the day, same for everyone

    curl http://localhost:3000/api/name
    curl http://localhost:3000/api/name/15
    curl http://localhost:3000/api/name/alliterate
    curl http://localhost:3000/api/stats
    curl http://localhost:3000/api/name-of-the-day

todo
====
* feedback link or something
* ~~show current version, revision history somewhere~~
* ~~keep a count of generated names~~ (see /api/stats)
* larger vocabulary
* ~~RESTful API~~ (see JSON API above)
* ~~link the adjective to wiktionary?~~
* ...
* selectable language / word sets


