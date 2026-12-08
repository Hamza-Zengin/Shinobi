package com.hamzazengin.shinobi.capabilities.data;

import com.hamzazengin.shinobi.capabilities.MissionLogic;
import com.hamzazengin.shinobi.capabilities.NinjaData;
import com.hamzazengin.shinobi.capabilities.NinjaMission;

/**
 * Manages active mission state, validation, and lifecycle delegation for {@link NinjaData}.
 */
public class NinjaMissionData {

    public void reset(NinjaData data) {
        data.setRawActiveMissionId("");
        data.setRawMissionProgress(0);
        data.setRawCompletedMissionsCount(0);
        data.setRawMissionStatus("NONE");
    }

    public String getActiveMissionId(NinjaData data) {
        String raw = data.getRawActiveMissionId();
        return raw != null ? raw : "";
    }

    public void setActiveMissionId(NinjaData data, String missionId) {
        data.setRawActiveMissionId(missionId);
    }

    public void setMissionProgress(NinjaData data, int progress) {
        MissionLogic.setMissionProgress(data, progress);
    }

    public void setCompletedMissionsCount(NinjaData data, int count) {
        data.setRawCompletedMissionsCount(Math.max(0, count));
    }

    public String getMissionStatus(NinjaData data) {
        String raw = data.getRawMissionStatus();
        return raw != null ? raw : NinjaMission.MissionStatus.NONE.name();
    }

    public void setMissionStatus(NinjaData data, String status) {
        data.setRawMissionStatus(status != null ? status : NinjaMission.MissionStatus.NONE.name());
    }

    public boolean acceptMission(NinjaData data, NinjaMission mission) {
        return MissionLogic.acceptMission(data, mission);
    }

    public boolean incrementMissionProgress(NinjaData data, int amount) {
        return MissionLogic.incrementMissionProgress(data, amount);
    }

    public void abandonMission(NinjaData data) {
        MissionLogic.abandonMission(data);
    }

    public boolean claimMissionReward(NinjaData data) {
        return MissionLogic.claimMissionReward(data);
    }
}
