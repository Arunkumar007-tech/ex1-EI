interface Vehicle {
    void start();
    void stop();
}

class Car implements Vehicle {
    @Override
    public void start() {
        System.out.println("Car started with engine ignition");
    }

    @Override
    public void stop() {
        System.out.println("Car stopped");
    }
}

class Truck implements Vehicle {
    @Override
    public void start() {
        System.out.println("Truck started with diesel engine");
    }

    @Override
    public void stop() {
        System.out.println("Truck stopped");
    }
}

class Bike implements Vehicle {
    @Override
    public void start() {
        System.out.println("Bike started with spark plug");
    }

    @Override
    public void stop() {
        System.out.println("Bike stopped");
    }
}

class VehicleFactory {
    public static Vehicle createVehicle(String type) {
        if (type.equalsIgnoreCase("CAR")) {
            return new Car();
        } else if (type.equalsIgnoreCase("TRUCK")) {
            return new Truck();
        } else if (type.equalsIgnoreCase("BIKE")) {
            return new Bike();
        }
        return null;
    }
}

public class VehicleManufacturingSystem {
    public static void main(String[] args) {
        Vehicle car = VehicleFactory.createVehicle("CAR");
        car.start();
        car.stop();

        System.out.println();

        Vehicle truck = VehicleFactory.createVehicle("TRUCK");
        truck.start();
        truck.stop();

        System.out.println();

        Vehicle bike = VehicleFactory.createVehicle("BIKE");
        bike.start();
        bike.stop();
    }
}