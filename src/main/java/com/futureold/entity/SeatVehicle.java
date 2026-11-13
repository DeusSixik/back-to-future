package com.futureold.entity;

import java.util.List;

import net.minecraft.entity.Entity;

/**
 * A vehicle of more passengers than 1.7.10's one rider (26.3's passenger list): the first rides it, the others sit on
 * its unseen seats ({@link EntityBoatSeat}), which it places and whose riders it places. The boat (two places) and the
 * happy ghast (four).
 */
public interface SeatVehicle {

    /** Puts a seat of its in its place (both sides; the client learns of its seats here). */
    void placeSeat(EntityBoatSeat seat);

    /** Puts the rider of a seat in its place. */
    void placeSeatRider(EntityBoatSeat seat, Entity rider);

    /** A loaded seat that found it again (server). */
    void adoptSeat(EntityBoatSeat seat);

    /** Whether the seat is still one of its own (server; else the seat leaves). */
    boolean hasSeat(EntityBoatSeat seat);

    /** A passenger gets off where it lets it. */
    void dismount(Entity rider);

    /** The mounted y offset a seat's rider sits at. */
    double seatMountedYOffset(EntityBoatSeat seat);

    /** getPassengers: the first, then those on its seats (server). */
    List<Entity> passengers();

    /** startRiding: the entity gets on where there is room (server). */
    void addPassenger(Entity rider);
}
