END CLINT — GAME MOD FOLDER TEMPLATE

This folder is a starter integration for a game you own or are authorised to modify.
It is NOT a universal injector and cannot force a menu into third-party games.

UNITY SETUP (your own Unity project):
1. Copy Unity/EndClintMenu.cs into your game's Assets/Scripts/ folder.
2. In Unity, create an empty GameObject named END_CLINT_Menu.
3. Attach EndClintMenu.cs to that GameObject.
4. Add the Unity XR package if your project does not already include it, then enter Play mode on Quest. Press the LEFT controller Y button to show/hide the menu. F1 remains available for testing in the Unity Editor.
5. Replace the example buttons with features implemented by your own game.

The sample menu only displays a small UI and toggles a local demo flag. It does not
modify other apps, read game memory, inject libraries, bypass anti-cheat, or grant privileges.
See menu-config.json for editable title and labels.

QUEST CONTROLS
- Left controller Y button toggles END CLINT (Unity XR primaryButton on XRNode.LeftHand).
- F1 is an optional Unity Editor testing shortcut only.
- This works after the script is integrated into your own Unity game project; it does not inject into installed games.
