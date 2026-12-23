# CreatorOS AI — Master Production Systems Specification

**Purpose:** Integrate three connected production systems into the existing CreatorOS AI Android project:

1. Professional Script Analysis & Scene/Shot Breakdown
2. Character Design, Identity Consistency & 2D Animation
3. AI Camera Director & Cinematography

This document is an implementation specification for the coding agent. It is not a substitute for implementing, connecting, and testing the actual software.

---

## IMPORTANT: Instructions to the coding agent

Before changing code:

1. Inspect the complete existing repository, current app architecture, backend (if present), database, build workflow, and all existing working features.
2. Create a short implementation plan listing the files/modules that need to be added or changed.
3. Do not create a separate unrelated application or replace the existing project.
4. Preserve the existing story-writing and story-saving functionality.
5. Do not delete or overwrite working features without explaining why and obtaining approval.
6. Implement the systems in small, testable stages. Do not build fake screens, placeholder buttons, or hard-coded demo results and call them complete.
7. Connect the three systems through shared structured project, scene, shot, character, asset, and timeline data.
8. Prefer free/open-source tools where practical. Do not activate paid APIs, subscriptions, GPU services, or incur costs without explicit user approval.
9. Clearly identify features that need an external service, cloud GPU, API key, or paid service. Provide a local/free alternative where practical.
10. Run available tests and the Android build after changes. Report exactly what passed, failed, remains incomplete, and any manual setup required.
11. Do not claim that the app automatically creates finished animation unless that capability is genuinely implemented and tested.
12. Keep the Android experience usable on a mobile phone.

## Shared production workflow

Hindi script
→ Full script understanding
→ Story structure
→ Scene breakdown
→ Shot breakdown
→ Character identification and assignment
→ Character model sheets / reusable assets
→ Background assignment or generation
→ Storyboard
→ Camera direction
→ Animation planning
→ 2D animation
→ Hindi voice generation or imported voice
→ Lip-sync
→ Music and sound effects
→ Editing and rendering
→ Quality checks
→ Final export

The Scene Breakdown Engine must provide structured information to the Character Engine and Camera Director. The Character Engine must provide stable character identities, model references, expressions, poses, and actions to the shot and animation systems. The Camera Director must use scene context, character positions, actions, and emotions.

Support 16:9 landscape videos and 9:16 vertical Shorts. Target 1080p where available infrastructure supports it; report hardware/service limitations honestly.

---

# SYSTEM 1 — Professional Script Analysis & Scene Breakdown Engine

## 1.1 Full script understanding

Analyze the complete script before splitting it. Identify:

- Beginning, middle, ending, main plot, and subplots
- Every character, role, relationship, and first appearance
- Dialogue speaker and exact original dialogue
- Narration and narrator text
- Locations and location changes
- Time of day, date/time references, weather, and environment
- Events, actions, entrances, exits, and important props
- Emotional tone, suspense, mystery, horror, comedy, and reveals
- Continuity dependencies between scenes

Do not blindly split after every sentence. Split according to meaningful changes in location, time, event, character group, or narrative situation.

## 1.2 Scene breakdown

Each scene must have:

- Stable Scene ID and scene number
- Scene title and short purpose
- Exact source-script references (sentence/paragraph IDs or text spans)
- Location, time of day, weather, and environment
- Characters present, entry/exit, and positions
- Main action and emotional tone
- Background and props required
- Lighting and atmosphere
- Dialogue/narration references
- Sound/music requirements
- Estimated duration
- Continuity notes

Avoid combining unrelated events or unnecessarily splitting one continuous action.

## 1.3 Shot breakdown

A scene may contain one or more shots as storytelling requires. Each shot must have:

- Stable Shot ID and parent Scene ID
- Shot purpose and visual description
- Shot size (establishing, wide, medium, close-up, insert, reaction, etc.)
- Camera angle and camera movement
- Composition and character placement
- Character action, pose, expression, body language, and eye direction
- Exact dialogue/narration reference and speaker
- Emotion and voice/acting direction
- Lip-sync requirement
- Background, props, lighting, and atmosphere
- Sound effects/music cues
- Estimated duration and transition
- Continuity notes for the next shot

Do not force a fixed number of shots per scene. Select shot count and duration based on the script and pacing.

## 1.4 Script coverage and dialogue integrity

Maintain a traceable mapping from every original script segment to its scene and shot(s).

Validate that:

- No dialogue or important event is omitted.
- No dialogue is duplicated accidentally.
- The correct character is assigned to each line.
- Narration remains narration.
- The story order is preserved unless the user approves a change.
- Original Hindi dialogue remains unchanged unless rewriting is requested.

Show warnings for script segments that have not been assigned to a scene or shot.

## 1.5 Timing

Estimate timing using dialogue duration, narration speed, actions, pauses, reactions, camera movement, suspense holds, and transitions.

If the user supplies a voice recording, use its actual duration and alignment as the timing reference. Do not cut, speed up, or stretch the original voice recording without permission. Allow manual timing edits.

## 1.6 Storyboard

Generate editable storyboard previews for each shot, showing composition, character positions, background, camera framing, action, emotion, and lighting.

Provide scene list, shot list, storyboard grid, individual shot preview, and timeline. The user must be able to edit and approve shots before animation.

---

# SYSTEM 2 — Character Design, Identity Consistency & 2D Animation

## 2.1 Character creation from script

Identify characters from the story and create original 2D cartoon designs. Each character should have a permanent Character ID and reusable identity profile containing:

- Name, role, and script context
- Face/head shape and proportions
- Eyes, eyebrows, nose, mouth, ears
- Hair and hairstyle
- Body proportions and silhouette
- Hands, fingers, legs, and feet
- Clothing, folds, shoes, and accessories
- Exact color references
- Distinguishing features
- Personality and typical expressions
- Speaking style and acting traits

Do not copy a reference video's exact characters or artwork. Use references only to understand broad, non-copyright-specific style qualities; create original designs.

## 2.2 Model sheets and asset library

For each character, support:

- Front, side, back, and three-quarter views
- Full-body model sheet
- Face close-up
- Expression sheet
- Pose sheet
- Hand and foot references
- Clothing and accessory references
- Reusable transparent character assets where supported

Save approved characters in a persistent Character Library. Reuse the same Character ID and approved model references across scenes and future projects. Do not silently redesign a character between shots.

## 2.3 Expressions and acting

Support appropriate expressions such as neutral, happy, sad, angry, surprised, scared, nervous, suspicious, confused, shocked, thinking, serious, smiling, laughing, whispering, and crying.

Expressions should control brows, eyelids, pupils, eye direction, mouth, jaw, and head movement. Include intensity levels where useful.

Body acting should support natural standing, walking, running, turning, looking back, sitting, standing up, pointing, holding objects, opening doors, breathing, and emotional reactions.

## 2.4 Actual 2D animation

Do not treat simple movement of a still image as complete character animation.

Where the chosen animation technology supports it, use rigged 2D parts and/or drawn key poses, breakdowns, and in-betweens. Maintain correct anatomy, proportions, line quality, and clothing across frames.

Walking should account for contact, down, passing, up, opposite contact, foot lift/landing, weight transfer, knee bend, arm swing, torso/head movement, and clothing follow-through.

Running should account for push-off, contact, compression, flight, landing, weight transfer, and coordinated limbs.

Also support turning, sitting, standing, looking around, hand gestures, object interaction, and emotional reactions.

Use interpolation only as a support; validate the resulting motion for sliding feet, broken joints, flicker, and inconsistent proportions.

## 2.5 Hindi dialogue, voice identity, and lip-sync

Assign each character a stable voice profile/ID where voice generation is available. Store permitted voice settings such as pitch range, tone, pace, pronunciation, accent/dialect preference, and emotional delivery.

For imported or generated Hindi audio, align dialogue to timestamps and appropriate mouth shapes/visemes. Ensure only the speaking character lip-syncs; listeners should remain appropriately silent. Do not claim phoneme-perfect Hindi lip-sync unless tested.

## 2.6 Character consistency checks

Check face, eyes, hair, body proportions, clothing, shoes, accessories, colors, model reference, pose continuity, and visual flicker.

Allow selective regeneration of a frame, pose, shot, or asset while preserving approved identity details. Support natural-language edits such as “change the jacket but keep the face, hair, body proportions, and colors unchanged.”

---

# SYSTEM 3 — AI Camera Director & Cinematography

## 3.1 Shot selection

Choose shot type based on story purpose, not randomly. Support:

- Establishing shot
- Extreme wide / wide shot
- Full shot
- Medium and medium close-up
- Close-up and extreme close-up
- Over-the-shoulder
- Two-shot and group shot
- Reaction shot
- Insert / detail shot
- POV
- Silhouette and reveal shot

## 3.2 Camera angles

Support eye-level, low-angle, high-angle, overhead, top-down, bird's-eye, worm's-eye, profile, three-quarter, front, rear, and Dutch angle when appropriate.

## 3.3 Camera movement

Support static camera, pan, tilt, push-in, pull-out, tracking, follow, dolly-like movement, arc/orbit, and controlled zoom where the rendering system supports them.

Do not add camera movement without a story reason. Avoid excessive zoom and unnecessary movement.

## 3.4 Composition and continuity

Plan character placement, headroom, look room, screen direction, foreground/background separation, empty compositing space, and readable action.

Maintain spatial continuity and the 180-degree rule in conversations where applicable. Keep eyelines, screen direction, character positions, and movement direction consistent between connected shots unless a deliberate transition is planned.

## 3.5 Horror and emotional cinematography

Use camera framing, movement, lighting, negative space, pacing, and reaction shots to support suspense and atmosphere. Do not rely on random camera shake or constant zoom.

Camera instructions must be linked to the scene's actual action and emotional purpose.

---

# INTEGRATION — ONE CONNECTED SYSTEM

Create shared structured data models (or equivalent architecture) for:

- Project
- ScriptSegment
- Scene
- Shot
- Character
- CharacterModel/Asset
- Background
- Prop
- Dialogue
- VoiceProfile
- AnimationAction
- CameraPlan
- TimelineItem
- QualityCheck

Use stable IDs and explicit references rather than relying only on display names or array positions.

Required dependency flow:

1. Script analysis creates source-linked story segments.
2. Scene Breakdown assigns every segment to scenes and shots.
3. Character Engine assigns stable Character IDs to shots.
4. Animation planning uses each shot's action, emotion, dialogue, and character model.
5. Camera Director uses the shot's purpose, action, emotion, and character placement.
6. Timeline combines shot durations, dialogue/audio timing, animation, and transitions.
7. Quality Control checks the complete sequence before rendering.

If any dependency is missing, show a clear warning instead of silently inventing information.

---

# MOBILE STUDIO — REQUIRED USER CONTROLS

Add or integrate these sections into the existing app without breaking existing screens:

- Script Analysis
- Scene Breakdown
- Shot Breakdown
- Storyboard
- Character Library
- Character Model Sheet
- Expressions and Poses
- Animation Editor/Preview
- Dialogue and Voice
- Lip-Sync
- Camera Director
- Timeline
- Continuity and Quality Check
- Selective Regeneration
- Export Settings

Every button must perform its advertised action. Show progress, errors, and saved status. Support save/resume where the current backend architecture allows it.

Natural-language editing examples:

- “Make this scene more suspenseful.”
- “Add a close-up when this character speaks.”
- “Change this shot to a low-angle view.”
- “Keep the character's appearance unchanged.”
- “Add a reaction shot.”
- “Make the walking animation more natural.”
- “Keep the original Hindi dialogue.”
- “Extend the pause, but do not change the supplied voice recording.”

---

# REQUIRED ACCEPTANCE TESTS

Use a sample Hindi horror script with multiple characters, dialogue, narration, at least two locations, a time change, and actions.

Verify and report:

1. Script is understood in the correct order.
2. All source text is mapped to scenes/shots.
3. No dialogue is missing, duplicated, or assigned to the wrong speaker.
4. Scene and shot boundaries make narrative sense.
5. Shot descriptions include camera, composition, action, emotion, and duration.
6. Character IDs remain stable across scenes.
7. Character model references are reused.
8. Animation plans describe actual movement, not only image translation.
9. Voice and lip-sync timing are represented correctly where supported.
10. Camera direction follows the story and maintains continuity.
11. User edits can be saved and reopened.
12. Existing story-writing and saving still work.
13. Android project builds successfully.

For each test, report PASS, FAIL, or NOT IMPLEMENTED with evidence. Do not mark a module complete if its core acceptance tests fail.

## Final delivery report

After implementation, provide:

- Files added/changed
- Features actually implemented
- Tests run and results
- Build status
- Known limitations
- External services/API keys/GPU requirements
- Any cost implications (do not purchase or enable anything)
- Exact next steps for the user

**Final instruction:** First inspect the repository and present the implementation plan. Then implement these three connected systems in stages. Do not merely add this document to the app and call the features implemented.
