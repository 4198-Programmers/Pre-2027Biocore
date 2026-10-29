package com.team4198.lib.mechanisms;

import java.util.ArrayList;
import java.util.List;

public class SimpleMotorMechanismConstants {

    private String name = "UNNAMED";

    private Motor leader;

    private List<Motor> followers = new ArrayList<>();

    public SimpleMotorMechanismConstants(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /**
     * @param motor - the leader motor of the config
     */
    public void setLeader(Motor motor) {
        leader = motor;
    }

    /**
     * @param controller - a follower motor to add to the config
     */
    public void addFollower(Motor follower, boolean inverted) {
        if (leader == null) {
            throw new IllegalArgumentException("Must have a leader motor before you add a follower motor");
        }

        followers.add(follower);

        leader.addFollower(follower, inverted);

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
        return followers;
    }
}
