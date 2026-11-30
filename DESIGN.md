# Design

Both apps pair the camera cat from the launcher with a forest-green capture card, a warm paper background and framed line icons. Expandable rows keep instructions close to the capture method they describe.

## Android

The first card shows the floating service's current state and one action to start or stop it. Android handles overlay and MediaProjection consent. Returning from overlay settings continues the authorization flow, and cancelling capture leaves the start action available.

The three method names on the home screen match the floating toolbar. Opening a method shows instructions. During capture, the toolbar hides so the saved image contains the selected screen. The folder row opens the system file picker at the screenshot destination.

## iOS

The first card explains that cross-app screenshots use system controls. Expandable guides cover device buttons, AssistiveTouch and Control Center recording. The help sheet explains cross-app access and system volume. Text follows Dynamic Type, and the layout gives instructions more room at accessibility sizes.
