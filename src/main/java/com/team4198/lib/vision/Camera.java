// Copyright (c) 2026 FRC Team 4198 - RoboCats
//
// Use of this source code is governed by the MIT license that can be
// found in the LICENSE file at the root directory of this project.

package com.team4198.lib.vision;

import java.util.List;
import java.util.Optional;

import org.photonvision.EstimatedRobotPose;
import org.photonvision.PhotonCamera;
import org.photonvision.PhotonPoseEstimator;
import org.photonvision.targeting.PhotonTrackedTarget;
import org.wpilib.fields.Field;
import org.wpilib.fields.Fields;
import org.wpilib.math.geometry.Transform3d;

/**
 * Wraps a {@link PhotonCamera} and turns its AprilTag results into robot pose estimates.
 */
public class Camera {

    /* This is like an ambiguity threshold; any tags under this threshold will be canceled out. */
    private final double TAG_TRUST = 0.5;

    private final String name;

    private final Transform3d robotToCamera;

    private final PhotonCamera photonCamera;

    private final PhotonPoseEstimator poseEstimator;

    private Optional<EstimatedRobotPose> poseEstimate = Optional.empty();

    public Camera(String name, Transform3d robotToCamera) {

        this.name = name;

        this.robotToCamera = robotToCamera;

        this.photonCamera = new PhotonCamera(name);

        this.poseEstimator = new PhotonPoseEstimator(
            Field.loadField(Fields.DEFAULT_FIELD), // TODO: Switch to 2027 Biocore field
            robotToCamera
        );
    }

    /**
     * This method updates the cameras. CALL THIS ONCE PER LOOP!
     */
    public void update() {
        for (var result : photonCamera.getAllUnreadResults()) {

            /*------Put estimation cancelations here------*/

            // Cancel out single tag estimates
            if (result.getMultiTagResult().isEmpty()) continue;


            /* 
             * Note about ambiguity:
             * Whenever an april tag is seen, it has an ambiguity score (trust score). It ALWAYS 
             * ranges from 0.0 to 1.0. The higher the score, the more ambiguous/less trust.
             */

            var targets = result.getTargets();

            /* Cancel out estimates with an average ambiguity of TAG_TRUST or higher */
            if (getAmbiguitySum(targets) > targets.size() * TAG_TRUST) continue;

            /*--------------------------------------------*/

            poseEstimate = poseEstimator.estimateCoprocMultiTagPose(result);
        }
    }

    /**
     * Gets the sum of the ambiguities of the targets.
     * 
     * @param targets - the april tags captured in the image
     * 
     * @return The sum of the targets' ambiguities
     */
    private double getAmbiguitySum(List<PhotonTrackedTarget> targets) {

        double ambiguitySum = 0;

        for (var target : targets) {
            ambiguitySum += target.getPoseAmbiguity();
        }

        return ambiguitySum;
    }

    /**
     * @return The name of the camera
     */
    public String getName() {
        return name;
    }

    /**
     * @return The robot relative {@Transform3d} of the camera
     */
    public Transform3d getRobotToCamera() {
        return robotToCamera;
    }

    /**
     * @return Empty if less than two tags are seen or are too ambiguous. Otherwise, it returns the
     *         pose estimate of the camera
     */
    public Optional<EstimatedRobotPose> getPoseEstimate() {
        return poseEstimate;
    }
}
