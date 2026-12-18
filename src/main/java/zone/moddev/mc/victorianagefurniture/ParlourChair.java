package zone.moddev.mc.victorianagefurniture;

import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition.BackAlignment;

/** The original balloon-backed parlour chair. */
public final class ParlourChair extends VictorianSeat {
	private static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(SeatFrameDefinition.builder()
			.seatWidthPixels(14)
			.seatDepthPixels(13)
			.seatTopHeightPixels(7.5)
			.seatThicknessPixels(1.5)
			.cushionThicknessPixels(1.5)
			.backHeightAboveSeatPixels(18.5)
			.backThicknessPixels(3)
			.backAlignment(BackAlignment.CENTRED)
			.riderInsetPixels(3.2)
			.modelFacesSouth()
			.build())
		.build();

	ParlourChair() {
		super(DESIGN);
	}
}
