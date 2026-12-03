package org.firstinspires.ftc.teamcode;

// Modeled after MaristBaseRobot2026_Quad from 1 Oct 2026
// Class containing basic structure of FTC team 25744 robot
// with instances of all motor, servos, sensors, etc
// and generic functions to operate robot
// To use, create an instance in TeleOp or Autonomous routine
// Don't put any gamepad button mappings in this file

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import java.lang.reflect.Constructor;
import java.util.List;

public class Base25744MecanumRobot2026 {
    // Add all public variable, motors, servos, sensors, etc below
    private Telemetry kTelemetry;  // This is local telemetry based on telemetry instance passed in init()
    DcMotor frontLeftDrive;
    DcMotor frontRightDrive;
    DcMotor backLeftDrive;
    DcMotor backRightDrive;
    DcMotor Agitator;
    Servo Feeder;
    Servo gateServo;
    ServoImplEx rightFlowerServo;
    ServoImplEx leftFlowerServo;;
    DcMotorEx intakeMotor;
    public DcMotorEx shooterMotor;
    final double kShooterTargetVelocity = 820;
    DcMotorEx kickerMotor;
    // This declares the IMU needed to get the current direction the robot is facing
    IMU imu;
    GoBildaPinpointDriver pinpoint;
    Limelight3A limelight;
    private LLStatus cameraStatus;
    private LLResult cameraResult;
    double currentPosition;

    // Below are Pose2D positions for the BioBuzz game
    Pose2D hiveRightShoot = new Pose2D(DistanceUnit.INCH, 49, -15, AngleUnit.DEGREES, -180);
    Pose2D hiveLeftShoot = new Pose2D(DistanceUnit.INCH, 60, 108, AngleUnit.DEGREES, 0);
    Pose2D leftPark = new Pose2D(DistanceUnit.INCH, 0, 101, AngleUnit.DEGREES, 0);
    Pose2D rightPark = new Pose2D(DistanceUnit.INCH, 5, 75, AngleUnit.DEGREES, 0);
    Pose2D flowerRight = new Pose2D (DistanceUnit.INCH, 88, -8, AngleUnit.DEGREES, -90);
    Pose2D flowerUp = new Pose2D(DistanceUnit.INCH, 120, 67, AngleUnit.DEGREES, 0);
    Pose2D flowerLeft = new Pose2D(DistanceUnit.INCH, 45, 99, AngleUnit.DEGREES, 90);
    Pose2D flowerDown = new Pose2D(DistanceUnit.INCH, 13,22,  AngleUnit.DEGREES, 180);
    Pose2D boomerangrightlow = new Pose2D(DistanceUnit.INCH, 17, 5, AngleUnit.DEGREES, 0);
    Pose2D boomerangrighthigh = new Pose2D(DistanceUnit.INCH, 64, -2, AngleUnit.DEGREES, 90);
    Pose2D boomeranglefthigh = new Pose2D(DistanceUnit.INCH, 66, 94, AngleUnit.DEGREES, -90);
    Pose2D boomerangleftlow = new Pose2D(DistanceUnit.INCH, 19, 94, AngleUnit.DEGREES, 0);




    Servo transfer;
    //Add any constants used to control the robot here
    // Constructor executed when instance is created
    public Base25744MecanumRobot2026 () {
        // leave blank as most configuration is completed in init() function
    }

    /* Initialize all Hardware components */
    public void init(HardwareMap hwMap, Telemetry tm) {
        kTelemetry = tm;
        //  Add all HardwareMap calls and complete initial configuration
        frontLeftDrive = hwMap.get(DcMotor.class, "front left");
        frontRightDrive = hwMap.get(DcMotor.class, "front right");
        backLeftDrive = hwMap.get(DcMotor.class, "back left");
        backRightDrive = hwMap.get(DcMotor.class, "back right");
        rightFlowerServo = hwMap. get(ServoImplEx.class,"right flower servo");
        leftFlowerServo = hwMap.get(ServoImplEx.class,"left flower servo");
        Feeder = hwMap.get(Servo.class, "Feeder");
        Agitator = hwMap.get(DcMotor.class, "Agitator");
        intakeMotor = hwMap.get(DcMotorEx.class,"intake motor");
        shooterMotor = hwMap.get(DcMotorEx.class, "shooter motor");
        gateServo = hwMap.get(Servo.class, "gate servo");
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        //PID Control
        //default: 10, 0, 0, 12 PIDF
        //experiment with d
        shooterMotor.setVelocityPIDFCoefficients(80, 0, 0, 17.2);

        //This is maybe PID???
        //shooterMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
               // new PIDFCoefficients(10, 0, 0, 12));

        kickerMotor = hwMap.get(DcMotorEx.class, "kicker motor");
        kickerMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // Get a reference to the sensor
        pinpoint = hwMap.get(GoBildaPinpointDriver.class, "pinpoint");
        limelight = hwMap.get(Limelight3A.class, "limelight");

        //transfer = hwMap.get(Servo.class, "Transfer feeder");
        //Widens the range of motion for the servos, gets the full angle
        leftFlowerServo.setPwmRange(new PwmControl.PwmRange(500, 2500));
        rightFlowerServo.setPwmRange(new PwmControl.PwmRange(500,2500));

        // We set the left motors in reverse which is needed for drive trains where the left
        // motors are opposite to the right ones.
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        //backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        // This uses RUN_USING_ENCODER to be more accurate.   If you don't have the encoder
        // wires, you should remove these
        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        imu = hwMap.get(IMU.class, "imu");
        // This needs to be changed to match the orientation on your robot
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.UP;

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));
        // Configure the sensor
        configurePinpoint();
        // Set the location of the robot - this should be the place you are starting the robot from
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));

        //telemetry.setMsTransmissionInterval(11);
        limelight.pipelineSwitch(0);
        //Starts polling for data.  If you neglect to call start(), getLatestResult() will return null.
        limelight.start();





    }

    // This routine drives the robot field relative
    public void driveFieldRelative(double forward, double right, double rotate) {
            // First, convert direction being asked to drive to polar coordinates
            double theta = Math.atan2(forward, right);
            double r = Math.hypot(right, forward);

        kTelemetry.addData("field Fw Ri Ro", "%.2f %.2f %.2f", forward, right, rotate);

        // Second, rotate angle by the angle the robot is pointing
            theta = AngleUnit.normalizeRadians(theta -
                    imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));

            // Third, convert back to cartesian
            double newForward = r * Math.sin(theta);
            double newRight = r * Math.cos(theta);

            // Finally, call the drive method with robot relative forward and right amounts
            drive(newForward, newRight, rotate);
        }



    // This routine drives the robot relative to itself
    public void drive(double forward, double right, double rotate) {
        // This calculates the power needed for each wheel based on the amount of forward,
        // strafe right, and rotate
        kTelemetry.addData("robot Fw Ri Ro", "%.2f %.2f %.2f", forward, right, rotate);
        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backRightPower = forward + right - rotate;
        double backLeftPower = forward - right + rotate;

        double maxPower = 1.0;
        double maxSpeed = 1.0;  // make this slower for outreaches

        // This is needed to make sure we don't pass > 1.0 to any wheel
        // It allows us to keep all of the motors in proportion to what they should
        // be and not get clipped
        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));

        // We multiply by maxSpeed so that it can be set lower for outreaches
        // When a young child is driving the robot, we may not want to allow full
        // speed.
        frontLeftDrive.setPower(maxSpeed * (frontLeftPower / maxPower));
        frontRightDrive.setPower(maxSpeed * (frontRightPower / maxPower));
        backLeftDrive.setPower(maxSpeed * (backLeftPower / maxPower));
        backRightDrive.setPower(maxSpeed * (backRightPower / maxPower));

        //kTelemetry.addData("front left power", frontLeftDrive.getPower());
        //kTelemetry.addData("front right power", frontRightDrive.getPower());
        kTelemetry.addData("back left power", backLeftDrive.getPower());
        kTelemetry.addData("back right power", backRightDrive.getPower());

    }
    public void runIntake(){
        intakeMotor.setPower(-1.0);
        Agitator.setPower(-1.0);
    }

    public void runIntakeBackwards(){
        intakeMotor.setPower(1.0);
        Agitator.setPower(1.0);

    }

    public void stopIntake(){
        Agitator.setPower(0.0);
        intakeMotor.setPower(0.0);
    }

    public void turnShooterOn() {
        //shooterMotor.setPower(-1.0);
        shooterMotor.setVelocity(kShooterTargetVelocity);
        kickerMotor.setVelocity(-650);


        //kickerMotor.setPower(0.001);
    }

    public void reverseShooter() {
        // Don't turn on kicker
        shooterMotor.setVelocity(-100);
    }

    public void stopShooting() {
        shooterMotor.setPower(0.0);
        kickerMotor.setPower(0.0);
    }

    public void resetPosition() {
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
    }
    public void pushTheBall() {
        Feeder.setPosition(1.0);
        //Agitator.setPower(-1.0);
        //intakeMotor.setPower(-0.3);
    }
    public void stopPushing() {
        Feeder.setPosition(0.5);
        //Agitator.setPower(0.0);
        //intakeMotor.setPower(0.0);
    }

    public void raiseFlowerArms(){
        leftFlowerServo.setPosition(0.475); // larger values raise left servo
        //rightservo a bit too low; decrease position by a hair
        rightFlowerServo.setPosition(0.33); // smaller values raise right servo
    }

    public void lowerFlowerArms(){
        //lower the servos by a bit more; lower left position, increase right position
        leftFlowerServo.setPosition(0.20); // smaller values lowers left servo
        rightFlowerServo.setPosition(0.60); // larger values lowers right servo
    }

    public void openGate (){
        // raise the servo gate and allow the pollen into the shooter
        gateServo.setPosition(1.0);
    }
    public void closeGate (){
        // lower the servo gate and prevent the pollen from going into the shooter
        // this is the expected starting position
        gateServo.setPosition(0.79);
    }

    public void increaseGateAngle (){
        currentPosition = gateServo.getPosition();
        gateServo.setPosition(currentPosition + 0.01);

    }
    public void decreaseGateAngle (){
        currentPosition = gateServo.getPosition();
        gateServo.setPosition(currentPosition - 0.01);

    }

    public void updateCamera(){
        cameraStatus = limelight.getStatus();
//        kTelemetry.addData("Name", "%s",
//                cameraStatus.getName());
//        kTelemetry.addData("LL", "Temp: %.1fC, CPU: %.1f%%, FPS: %d",
//                cameraStatus.getTemp(), cameraStatus.getCpu(),(int)cameraStatus.getFps());
//        kTelemetry.addData("Pipeline", "Index: %d, Type: %s",
//                cameraStatus.getPipelineIndex(), cameraStatus.getPipelineType());

        cameraResult = limelight.getLatestResult();
        if (cameraResult.isValid()) {
            // Access general information
            double captureLatency = cameraResult.getCaptureLatency();
            double targetingLatency = cameraResult.getTargetingLatency();
            double parseLatency = cameraResult.getParseLatency();
            //kTelemetry.addData("LL Latency", captureLatency + targetingLatency);
            //kTelemetry.addData("Parse Latency", parseLatency);
            //kTelemetry.addData("tx", cameraResult.getTx());
            //kTelemetry.addData("txnc", cameraResult.getTxNC());
            //kTelemetry.addData("ty", cameraResult.getTy());
            //kTelemetry.addData("tync", cameraResult.getTyNC());

            // Access fiducial results
            List<LLResultTypes.FiducialResult> fiducialResults = cameraResult.getFiducialResults();
            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                kTelemetry.addData("Fiducial", "ID: %d, Family: %s, X: %.2f, Y: %.2f", fr.getFiducialId(), fr.getFamily(), fr.getTargetXDegrees(), fr.getTargetYDegrees());
            }
        } else {
            kTelemetry.addData("Limelight", "No data available");
        }
    }
    public double getBestCameraTargetX(){
        if (cameraResult.isValid()){
            return cameraResult.getTx();
        } else {
            return 0.0;
        }
    }
    public double getBestCameraTargetY(){
        if (cameraResult.isValid()){
            return cameraResult.getTy();
        } else {
            return 0.0;
        }
    }

    //  Add methods to operate all servos and get data from any sensors
    public void configurePinpoint(){
        /*
         *  Set the odometry pod positions relative to the point that you want the position to be measured from.
         *
         *  The X pod offset refers to how far sideways from the tracking point the X (forward) odometry pod is.
         *  Left of the center is a positive number, right of center is a negative number.
         *
         *  The Y pod offset refers to how far forwards from the tracking point the Y (strafe) odometry pod is.
         *  Forward of center is a positive number, backwards is a negative number.
         */
        pinpoint.setOffsets(85.0, -140.0, DistanceUnit.MM); //these are tuned for 3110-0002-0001 Product Insight #1

        /*
         * Set the kind of pods used by your robot. If you're using goBILDA odometry pods, select either
         * the goBILDA_SWINGARM_POD, or the goBILDA_4_BAR_POD.
         * If you're using another kind of odometry pod, uncomment setEncoderResolution and input the
         * number of ticks per unit of your odometry pod.  For example:
         *     pinpoint.setEncoderResolution(13.26291192, DistanceUnit.MM);
         */
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        /*
         * Set the direction that each of the two odometry pods count. The X (forward) pod should
         * increase when you move the robot forward. And the Y (strafe) pod should increase when
         * you move the robot to the left.
         */
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD
        );

        /*
         * Before running the robot, recalibrate the IMU. This needs to happen when the robot is stationary
         * The IMU will automatically calibrate when first powered on, but recalibrating before running
         * the robot is a good idea to ensure that the calibration is "good".
         * resetPosAndIMU will reset the position to 0,0,0 and also recalibrate the IMU.
         * This is recommended before you run your autonomous, as a bad initial calibration can cause
         * an incorrect starting value for x, y, and heading.
         */
        pinpoint.resetPosAndIMU();
    }

}
