package com.team4198.lib.mechanisms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.team4198.lib.motor.Motor;

public class SimpleMotorMechanismConfig {

    private String name;

    private Motor leader;

    private List<Motor> followers = new ArrayList<>();

    public SimpleMotorMechanismConfig(String name) {
        this.name = name;
    }

    /**
     * @return The name of the mechanism
     */
    public String getName() {
        return name;
    }

    /**
     * @param motor - the leader motor of the config
     * 
     * @throws IllegalStateException if there are followers before you set the leader motor
     */
    public void setLeader(Motor motor) {
        if (!followers.isEmpty()) {
            throw new IllegalStateException(
                "Set the leader before followers!"
            );
        }
        leader = motor;
    }

    /**
     * @param follower - a follower motor to add to follow the leader
     * @param inverted - true if this motor should spin opposite to the leader
     */
    public void addFollower(Motor.Unconfigured follower, boolean inverted) {
        if (leader == null) {
            throw new IllegalArgumentException(
                "Must have a leader motor before you add a follower motor"
            );
        }

        followers.add(follower.follow(leader, inverted).configure());
    }

    public void addFollower(Motor.Unconfigured follower) {
        if (leader == null) {
            throw new IllegalArgumentException(
                "Must have a leader motor before you add a follower motor"
            );
        }

        followers.add(follower.follow(leader).configure());
    }

    /**
     * @return The leader motor
     */
    public Motor getLeader() {
        return leader;
    }

    /**
     * @param index - index of the follower
     * @return The follower motor at the specified index
     */
    public Motor getFollower(int index) {
        if (index < 0 || index > followers.size() - 1) {
            throw new IllegalArgumentException("Index is out of bounds");
        }
        return followers.get(index);
    }

    /**
     * @return The list of follower motors in this config
     */
    public List<Motor> getFollowers() {
        return Collections.unmodifiableList(followers);
    }

    /**
     * @return All motors in this mechanism
     */
    public List<Motor> getAllMotors() {
        
        List<Motor> all = new ArrayList<>();

        if (leader != null) {
            all.add(leader);
        }

        all.addAll(followers);

        return Collections.unmodifiableList(all);
    }
}