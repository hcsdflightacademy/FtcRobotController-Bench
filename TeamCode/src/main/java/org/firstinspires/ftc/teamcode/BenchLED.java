
package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name="Digital_Channel_Script", group="Linear OpMode")
public class BenchLED extends LinearOpMode {
    DigitalChannel digitalInput;

    @Override
    public void runOpMode() {
        digitalInput = hardwareMap.get(DigitalChannel.class, "digitalInput");
        digitalInput.setMode(DigitalChannel.Mode.INPUT);

        waitForStart();
        while (opModeIsActive()) {
            boolean state = digitalInput.getState();
            telemetry.addData("Digital Input", state);
            telemetry.update();
        }
    }
}

