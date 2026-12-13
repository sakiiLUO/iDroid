// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.os.Build;

/**
 * What this build of the app does by itself on the phones it was built for, before any setting
 * in the app: the ones whose limits it was measured against (README, "Requirements"). Each is
 * a default; what the app sets from it can still be changed in the app.
 */
final class DeviceProfile {
    /** What the guide and the settings call the phone, or null where it is not one of these. */
    final String name;
    /**
     * Boot iOS without the GPU's host even where the package carries one: the phone draws on
     * the processor. Its GPU is either below metal2vulkan's floor or draws slower than the
     * processor does, and the host takes memory this phone does not have to spare.
     */
    final boolean cpuRendering;
    /**
     * Boot iOS without the camera service on the GPU (`--gpu-not cameracaptured`, Gpu.java):
     * a guard for a GPU that is above the floor and has little memory, where a camera opening
     * would take the rest (issue #370, #907). Nothing to do on a phone that draws on the CPU.
     */
    final boolean cameraOffGpu;
    /**
     * The system's services the app trims at an armed boot, spare where null: the guest's file
     * of the ones not to start (ikernel's `--guest-env`, GuestFiles). Fewer processes are less
     * memory for SpringBoard, which is what a 6 GB phone runs short of.
     */
    final String[] fewerServices;

    private DeviceProfile(String name, boolean cpuRendering, boolean cameraOffGpu, String[] fewerServices) {
        this.name = name;
        this.cpuRendering = cpuRendering;
        this.cameraOffGpu = cameraOffGpu;
        this.fewerServices = fewerServices;
    }

    private static final DeviceProfile NONE = new DeviceProfile(null, false, false, null);

    /**
     * The profile for this device, or, where the phone is not one of the two this tree carries
     * profiles for, the one the package was built for alone (build-apk.sh's -Didroid.profile=,
     * written into the package's resources as idroid.DeviceModel): a package made for the HONOR
     * 50 behaves as that phone's even where it reports another model, which is how two packages
     * differ where the app cannot tell the phones apart.
     */
    static DeviceProfile current(android.content.Context c) {
        UserProfile user = UserProfile.forModel(Build.MODEL);
        if (user != null) return user.profile;
        int id = c.getResources().getIdentifier("idroid_DeviceModel", "string", c.getPackageName());
        if (id == 0) return NONE;
        user = UserProfile.forModel(c.getString(id));
        return user != null ? user.profile : NONE;
    }

    /** The phones this build was made for, and the model number of each. */
    enum UserProfile {
        HONOR_50(",NTH-AN00,ANY-NX1,", new DeviceProfile("HONOR 50", false, true, null)),
        MATE_20(",HMA-AL00,HMA-L29,HMA-L09,", new DeviceProfile("HUAWEI Mate 20", true, false, null));

        final String models;
        final DeviceProfile profile;

        UserProfile(String models, DeviceProfile profile) {
            this.models = models;
            this.profile = profile;
        }

        static UserProfile forModel(String buildModel) {
            String model = buildModel == null ? "" : buildModel.toUpperCase(java.util.Locale.ROOT);
            if (model.isEmpty()) return null;
            for (UserProfile u : values()) if (u.models.contains("," + model + ",")) return u;
            return null;
        }
    }
}
