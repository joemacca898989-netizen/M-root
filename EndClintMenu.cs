using UnityEngine;
using UnityEngine.XR;

// Safe sample UI for a Unity game project you own or are authorised to modify.
// On Meta Quest, the left controller Y button toggles the menu.
public class EndClintMenu : MonoBehaviour
{
    public bool allowKeyboardToggleInEditor = true;
    private bool visible;
    private bool demoOption;
    private bool previousY;
    private Rect windowRect = new Rect(24, 24, 300, 210);

    void Update()
    {
        // Quest Y button is the left controller's primary button.
        var leftHand = InputDevices.GetDeviceAtXRNode(XRNode.LeftHand);
        bool yPressed;
        if (leftHand.isValid && leftHand.TryGetFeatureValue(CommonUsages.primaryButton, out yPressed))
        {
            if (yPressed && !previousY) visible = !visible;
            previousY = yPressed;
        }
        else
        {
            previousY = false;
        }

        // Optional keyboard shortcut for testing in the Unity Editor.
        if (allowKeyboardToggleInEditor && Application.isEditor && Input.GetKeyDown(KeyCode.F1))
            visible = !visible;
    }

    void OnGUI()
    {
        if (!visible) return;
        windowRect = GUI.Window(73104, windowRect, DrawWindow, "END CLINT");
    }

    void DrawWindow(int id)
    {
        GUILayout.Label("Game-owned Quest menu template");
        demoOption = GUILayout.Toggle(demoOption, "Enable demo option");
        GUILayout.Label("Demo option: " + (demoOption ? "ON" : "OFF"));
        if (GUILayout.Button("Close menu")) visible = false;
        GUI.DragWindow(new Rect(0, 0, 10000, 24));
    }
}
