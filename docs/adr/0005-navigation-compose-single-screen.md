# Navigation Compose installed for a single-screen app

Thunder currently has one screen (the task list) with dialog overlays for create/edit — there is no second destination to navigate to. Jetpack Navigation Compose is still included, with a single-destination `NavHost`, as deliberate future-proofing rather than dead weight. If this doesn't get used, revisit removing it.
