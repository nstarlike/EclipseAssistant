# EclipseAssistant
Eclipse Plugin Project to assist development

## Specified resource decorator

The plugin colors the names of resources listed in `resources.dat` red in Eclipse views.
Add one exact resource name per line; blank lines and lines beginning with `#` are ignored.

The plugin checks, in order:

1. The path in the `eclipseassistant.resources` system property.
2. `resources.dat` at the workspace root.
3. `resources.dat` in the process working directory.
4. `resources.dat` in the EclipseAssistant bundle state location.
