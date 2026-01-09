package com.example.activity.dto;

import com.example.activity.entity.Activity;
import lombok.Data;

import java.time.format.DateTimeFormatter;

@Data
public class ActivityAndStatus {
    private Activity activity;
    private String status;
    public String getFormattedStartTime() {
        if (activity != null && activity.getActivityStartTime() != null) {
            return activity.getActivityStartTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
        }
        return "未设置";
    }

    public String getFormattedEndTime() {
        if (activity != null && activity.getActivityEndTime() != null) {
            return activity.getActivityEndTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
        }
        return "未设置";
    }

    public String getFormattedRegistrationStartTime() {
        if (activity != null && activity.getRegistrationStartTime() != null) {
            return activity.getRegistrationStartTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
        }
        return "未设置";
    }

    public String getFormattedRegistrationEndTime() {
        if (activity != null && activity.getRegistrationEndTime() != null) {
            return activity.getRegistrationEndTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
        }
        return "未设置";
    }

    public String getFormattedUpdatedTime() {
        if (activity != null && activity.getUpdatedTime() != null) {
            return activity.getUpdatedTime().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
        }
        return "";
    }
}
