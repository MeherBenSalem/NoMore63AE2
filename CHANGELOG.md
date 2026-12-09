# Core RPG - Quests Engine — Changelog

## Unreleased

### New
* **Add a task or reward to many quests at once.** In the quest panel, right-click a task or reward and choose
  **Copy**. Then select quests on the map (shift-click, shift-drag or Ctrl+A), right-click, and choose **Paste task
  into N quests** (or reward). Each quest gets its own copy with all the same settings, in one edit: if any quest
  can't take it, nothing changes. Right after, **Undo last bulk paste** on the same menu removes those copies.
  When some of the quests are already completed, the confirm screen warns that players who finished them may be able
  to claim a pasted reward right away. Server and players need this version.

## 1.0.2

### New
* Now available for **Minecraft 1.20.1** (Fabric and Forge), **26.2** and **26.3** (Fabric and NeoForge), next to
  1.21.1 (Fabric and NeoForge). Pick the jar that matches both your Minecraft version and your loader; the names are
  now `corerpg_quests-<loader>-<minecraft>-<version>.jar`.
* On 1.20.1 items carry NBT instead of data components: item filters' `component(...)` checks the matching NBT, and
  items saved in a quest book with 1.21-style components load without that extra data.
* On 26.2 and 26.3 locked quests show their item icons untinted and long button labels are cut off instead of
  scrolling; on 26.3 the right-click area tools recognise axes, shovels and hoes by their item tags.

## 1.0.1

### Fixed
* The chapter list of the quest book flickered when you kept scrolling after reaching its end: every wheel tick drew
  one frame scrolled past the last chapter before snapping back. The list now stops at its end.

## 1.0.0

First release, for Minecraft 1.21.1 on NeoForge and Fabric. This repository previously held No More 63 AE2, which is
retired; its history stays in git.

### Quest book
* Chapters and chapter groups, quest canvas with pan, zoom, 11 node shapes, dependency lines that show state,
  quest links between chapters and decorative, clickable chapter images.
* Quest panel with paged story text, inline images, tasks, rewards, choice rewards, requirements and unlocks.
* Search, pinned-quest HUD tracker, toasts, emergency items, quest book item kept on death.

### Progression
* Quest and chapter dependencies with all/any/started modes and "N of", linear and flexible progression,
  sequential and optional tasks, optional and repeatable quests with cooldowns, branching choices, visibility rules,
  completion commands, progress locking and reward blocking.
* 24 task types and 12 reward types; reward tables with random, choice and all modes; loot crates that mobs drop.

### Editor
* In-game editing for operators: create, move, select, copy/paste and delete; dependency linking; a property editor
  generated from each object's schema; text editor with formatting and preview; reward table editor.
* Books are plain JSON in `config/corerpg_quests/book/`, one file per chapter and reward table.

### Teams, stages, filters, vein mining
* Personal teams, parties (owner, officers, members, allies, invites, free to join), server teams, team chat,
  shared progress and team stages; team screen and `/team` commands.
* Smart filter language and Smart Filter item with an editor and live preview.
* Vein mining with six shapes, limits and costs, merge tags, drop gathering, crop harvesting and area tools.
