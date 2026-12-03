package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import java.util.List;

@TeleOp(name="Jarvis: Teleop", group="Iterative OpMode")
public class Jarvis_Teleop extends OpMode {
    private ElapsedTime runtime = new ElapsedTime();

    Base25744MecanumRobot2026 jarvis = new Base25744MecanumRobot2026();

    /*
     * Code to run ONCE when the driver hits INIT
     */
    @Override
    public void init() {
        // Any code to configure/initialize jarvis should be in init(hardwareMap) method of Base25744MecanumRobot2026
        jarvis.init(hardwareMap, telemetry);

        // Tell the driver that initialization is complete.
        telemetry.addData("Status", "Initialized");
        telemetry.update();


    }


    /*
     * Code to run ONCE when the driver hits START
     */
    @Override
    public void start() {
        runtime.reset();
    }

    /*
     * Code to run REPEATEDLY after the driver hits START but before they hit STOP
     */
    @Override
    public void loop() {
        telemetry.addData("Status", "Run Time: " + runtime.toString());
        telemetry.addLine("Press START to reset Yaw");
        telemetry.addLine("Hold right bumper to drive in robot relative");
        //telemetry.addLine("The left joystick sets the robot direction");
        //telemetry.addLine("Moving the right joystick left and right turns the robot");
        //telemetry.addLine("Push your robot around to see it track");
        telemetry.addLine("Press B to reset the PinPoint position");

        jarvis.updateCamera();

        // If you press the A button, then you reset the Yaw to be zero from the way
        // the robot is currently pointing
        if (gamepad1.start) {
            jarvis.imu.resetYaw();
        }
        // If you press the right bumper, you get a drive from the point of view of the robot
        // (much like driving an RC vehicle)
        if (gamepad1.right_bumper) {
            jarvis.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        } else {
            jarvis.driveFieldRelative(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        }

        if(gamepad1.b){
            // You could use readings from April Tags here to give a new known position to the pinpoint
            jarvis.resetPosition();
        }

        if (gamepad1.y) {
            jarvis.raiseFlowerArms();
        }

        if (gamepad1.a) {
            jarvis.lowerFlowerArms();
        }

         if(gamepad2.left_trigger_pressed) {
             jarvis.runIntake();
         } else if (gamepad2.left_bumper) {
             jarvis.runIntakeBackwards();
         } else{
             jarvis.stopIntake();
         }

        if(gamepad2.right_trigger_pressed) {
            //1.shoot ball 2. open gate 3. pushball
            jarvis.turnShooterOn();
            telemetry.addData("Shooter Velocity: ", jarvis.shooterMotor.getVelocity());
            //telemetry.addData("PID", jarvis.shooterMotor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER));
            telemetry.addData("Kicker Velocity: ", jarvis.kickerMotor.getVelocity());
            // add if statement to control gate when shooter up to speed
            if (jarvis.shooterMotor.getVelocity() >= jarvis.kShooterTargetVelocity*0.95) {
                jarvis.openGate();
                jarvis.pushTheBall();
            }
        }else {
            jarvis.stopShooting();
            jarvis.closeGate();
            jarvis.stopPushing();
            telemetry.addData("Shooter Velocity: ", jarvis.shooterMotor.getVelocity());
            telemetry.addData("Kicker Velocity: ", jarvis.kickerMotor.getVelocity());
        }

        if (gamepad2.x){
            jarvis.openGate();
        }

        if (gamepad2.b){
            jarvis.closeGate();
        }









        jarvis.pinpoint.update();
        Pose2D pose2D = jarvis.pinpoint.getPosition();
        telemetry.addData("X coordinate (IN)", pose2D.getX(DistanceUnit.INCH));
        telemetry.addData("Y coordinate (IN)", pose2D.getY(DistanceUnit.INCH));
        telemetry.addData("Heading angle (DEGREES)", pose2D.getHeading(AngleUnit.DEGREES));

        //  Add any telemetry with instructions specific to this OpMode


        // Add all gamepad button mappings with calls to robot methods


        telemetry.update();
    }


}
