package com.seedfinding.mcnoise.perlin;

import com.seedfinding.mccore.util.data.Triplet;
import com.seedfinding.mcnoise.noise.Noise;
import com.seedfinding.mcnoise.utils.MathHelper;
import com.seedfinding.mcseed.rand.JRand;

import static com.seedfinding.mcnoise.utils.MathHelper.floor;
import static com.seedfinding.mcnoise.utils.MathHelper.grad;
import static com.seedfinding.mcnoise.utils.MathHelper.lerp3;
import static com.seedfinding.mcnoise.utils.MathHelper.smoothStep;

public class PerlinNoiseSampler extends Noise {

	public PerlinNoiseSampler(JRand rand) {
		super(rand);
	}

	public double sample(double x, double y, double z, double yAmplification, double minY) {
		// Keep the cell and its corners in locals to avoid allocating the public helpers' arrays.
		x += this.originX;
		y += this.originY;
		z += this.originZ;
		int sectionX = floor(x);
		int sectionY = floor(y);
		int sectionZ = floor(z);
		double x0 = x - sectionX;
		double y0 = y - sectionY;
		double z0 = z - sectionZ;

		// The fade uses the original height, even when the gradient uses a stepped height.
		double fadeY = smoothStep(y0);
		y0 = adjustY(y0, yAmplification, minY);
		double x1 = x0 - 1.0D;
		double y1 = y0 - 1.0D;
		double z1 = z0 - 1.0D;

		int left = lookup(sectionX) + sectionY;
		int right = lookup(sectionX + 1) + sectionY;
		int p00 = lookup(left) + sectionZ;
		int p10 = lookup(right) + sectionZ;
		int p01 = lookup(left + 1) + sectionZ;
		int p11 = lookup(right + 1) + sectionZ;

		return lerp3(smoothStep(x0), fadeY, smoothStep(z0),
			gradient(p00, x0, y0, z0), gradient(p10, x1, y0, z0),
			gradient(p01, x0, y1, z0), gradient(p11, x1, y1, z0),
			gradient(p00 + 1, x0, y0, z1), gradient(p10 + 1, x1, y0, z1),
			gradient(p01 + 1, x0, y1, z1), gradient(p11 + 1, x1, y1, z1));
	}

	// At y = -originY, both the section and the fade are zero. Only the lower XZ plane contributes.
	double sampleDefaultY(double x, double z) {
		x += this.originX;
		z += this.originZ;
		int sectionX = floor(x);
		int sectionZ = floor(z);
		double x0 = x - sectionX;
		double z0 = z - sectionZ;
		double x1 = x0 - 1.0D;
		double z1 = z0 - 1.0D;

		int left = lookup(lookup(sectionX)) + sectionZ;
		int right = lookup(lookup(sectionX + 1)) + sectionZ;
		return MathHelper.lerp2(smoothStep(x0), smoothStep(z0),
			gradient(left, x0, 0.0D, z0), gradient(right, x1, 0.0D, z0),
			gradient(left + 1, x0, 0.0D, z1), gradient(right + 1, x1, 0.0D, z1));
	}

	private double gradient(int index, double x, double y, double z) {
		int hash = lookup(index) & 0xF;
		double dot = MathHelper.dot(MathHelper.GRADIENTS[hash], x, y, z);
		// The unused axis contributes 0 * coordinate, which can change signed zero or produce NaN.
		return dot == 0.0D || Double.isNaN(dot) ? grad(hash, x, y, z) : dot;
	}

	private static double adjustY(double y, double yAmplification, double minY) {
		if (yAmplification == 0.0D) {
			return y;
		}
		return y - floor(Math.min(minY, y) / yAmplification) * yAmplification;
	}

	public Triplet<int[], double[], double[]> getArgs(double x, double y, double z, double yAmplification, double minY) {
		double offsetX = x + this.originX;
		double offsetY = y + this.originY;
		double offsetZ = z + this.originZ;
		// this could be done with modf
		int sectionX = floor(offsetX);
		int sectionY = floor(offsetY);
		int sectionZ = floor(offsetZ);
		double localX = offsetX - (double)sectionX;
		double localY = offsetY - (double)sectionY;
		double localZ = offsetZ - (double)sectionZ;

		double fadeLocalX = smoothStep(localX);
		double fadeLocalY = smoothStep(localY);
		double fadeLocalZ = smoothStep(localZ);

		localY = adjustY(localY, yAmplification, minY);
		return new Triplet<>(new int[] {sectionX, sectionY, sectionZ}, new double[] {localX, localY, localZ}, new double[] {fadeLocalX, fadeLocalY, fadeLocalZ});
	}

	public double[] samplePermutations(int[] section, double[] local) {
		int pXY = this.lookup(section[0]) + section[1];
		int pX1Y = this.lookup(section[0] + 1) + section[1];

		int ppXYZ = this.lookup(pXY) + section[2];
		int ppX1YZ = this.lookup(pX1Y) + section[2];

		int ppXY1Z = this.lookup(pXY + 1) + section[2];
		int ppX1Y1Z = this.lookup(pX1Y + 1) + section[2];

		double x1 = grad(this.lookup(ppXYZ), local[0], local[1], local[2]);
		double x2 = grad(this.lookup(ppX1YZ), local[0] - 1.0D, local[1], local[2]);
		double x3 = grad(this.lookup(ppXY1Z), local[0], local[1] - 1.0D, local[2]);
		double x4 = grad(this.lookup(ppX1Y1Z), local[0] - 1.0D, local[1] - 1.0D, local[2]);
		double x5 = grad(this.lookup(ppXYZ + 1), local[0], local[1], local[2] - 1.0D);
		double x6 = grad(this.lookup(ppX1YZ + 1), local[0] - 1.0D, local[1], local[2] - 1.0D);
		double x7 = grad(this.lookup(ppXY1Z + 1), local[0], local[1] - 1.0D, local[2] - 1.0D);
		double x8 = grad(this.lookup(ppX1Y1Z + 1), local[0] - 1.0D, local[1] - 1.0D, local[2] - 1.0D);

		return new double[] {x1, x2, x3, x4, x5, x6, x7, x8};
	}

}
