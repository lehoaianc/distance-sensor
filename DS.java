package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "Outtake: Safe One Ball", group = "Production")
public class DS extends LinearOpMode {
    private DistanceSensor sensorDistance;
    private DcMotor motorShooter; //banh nho o tren de ban bong ra
    private DcMotor motorFeeder; // 2 banh to o duoi de day bong len
    private enum OuttakeState {
        IDLE,               // chờ
        SPIN_UP,            // xoay lên đỉnh để bắn
        FEEDING,            // Đùn bóng
        ANTI_INERTIA_BRAKE, // Phanh
        RESET_WAIT          // Đợi nhả
    }

    private OuttakeState currentState = OuttakeState.IDLE;
    private ElapsedTime stateTimer = new ElapsedTime();
    private final double BALL_THRESHOLD_CM = 6.0;   // có bóng
    private final double SPIN_UP_TIME_MS = 150.0;   // Thời gian bóng trên xoay để lên đinhr
    private final double BRAKE_PULSE_MS = 40.0;     // Thời gian phanh

    @Override
    public void runOpMode() {

        sensorDistance = hardwareMap.get(DistanceSensor.class, "sensor_distance");
        motorShooter = hardwareMap.get(DcMotor.class, "motor_shooter");
        motorFeeder = hardwareMap.get(DcMotor.class, "motor_feeder");

        motorShooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorFeeder.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Ready! Press Play to start.");
        telemetry.update();

        waitForStart();
        stateTimer.reset();

        while (opModeIsActive()) {

            double currentDistance = sensorDistance.getDistance(DistanceUnit.CM);

            switch (currentState) {

                case IDLE:
                    motorShooter.setPower(0.0);
                    motorFeeder.setPower(0.0);

                    if (gamepad1.a && currentDistance < BALL_THRESHOLD_CM) {
                        stateTimer.reset();
                        currentState = OuttakeState.SPIN_UP;
                    }
                    break;

                case SPIN_UP:
                    motorShooter.setPower(1.0);
                    motorFeeder.setPower(0.0);

                    if (stateTimer.milliseconds() >= SPIN_UP_TIME_MS) {
                        currentState = OuttakeState.FEEDING;
                    }
                    break;

                case FEEDING:
                    motorShooter.setPower(1.0);
                    motorFeeder.setPower(0.8);

                    //->phanh
                    if (currentDistance > BALL_THRESHOLD_CM) {
                        stateTimer.reset();
                        currentState = OuttakeState.ANTI_INERTIA_BRAKE;
                    }
                    break;

                case ANTI_INERTIA_BRAKE:
                    motorShooter.setPower(1.0);
                    motorFeeder.setPower(-0.3);

                    if (stateTimer.milliseconds() >= BRAKE_PULSE_MS) {
                        motorFeeder.setPower(0.0);
                        motorShooter.setPower(0.0);
                        currentState = OuttakeState.RESET_WAIT;
                    }
                    break;

                case RESET_WAIT:
                    if (!gamepad1.a) {
                        currentState = OuttakeState.IDLE;
                    }
                    break;
            }

            telemetry.addData("TRẠNG THÁI OUTTAKE", currentState);
            telemetry.addData("Khoảng cách cảm biến (cm)", String.format("%.1f", currentDistance));
            telemetry.addData("chờ bắn?", (currentDistance < BALL_THRESHOLD_CM) ? "CÓ" : "KHÔNG");
            telemetry.update();
        }
    }
}