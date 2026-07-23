# User-selectable sort modes (supersedes the no-sorting rule)

The original spec (`.scratch/task-list/spec.md`) fixed list ordering to plain creation order, explicitly ruling out grouping/sorting by priority or completion. That's superseded: the list now supports three user-selectable sort modes — creation order, priority (High → Medium → Low), and completion status (incomplete → done) — chosen via a toolbar control, applied client-side over whatever Room already returns. Within a priority or completion tier, tasks keep their relative creation order as a stable tiebreaker.

This only changes presentation ordering. ADR-0003's replace-all reconciliation is unaffected: Room still stores/returns rows in creation order, and sorting is applied in the ViewModel on top of that, the same layer search filtering (ticket 13) is applied in.
