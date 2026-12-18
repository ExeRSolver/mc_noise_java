package com.seedfinding.mcnoise;


import com.seedfinding.mcnoise.perlin.OctavePerlinNoiseSampler;
import com.seedfinding.mcnoise.perlin.PerlinNoiseSampler;
import com.seedfinding.mcnoise.simplex.OctaveSimplexNoiseSampler;
import com.seedfinding.mcnoise.simplex.SimplexNoiseSampler;
import com.seedfinding.mcnoise.utils.MathHelper;
import com.seedfinding.mcseed.rand.JRand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NoiseTest {
	@Test
	public void testMaintainPrecision() {
		double limit = 16_777_216.0D;
		double period = 2 * limit;
		for (double d : new double[] {-0.0D, 123.5D, -123.5D, Math.nextDown(limit), limit, Math.nextUp(limit), Math.nextDown(-limit), -limit, Math.nextUp(-limit)}) {
			double expected = d - Math.floor(d / period + 0.5D) * period;
			assertEquals(expected, MathHelper.maintainPrecision(d));
		}
	}

	@Test
	@DisplayName("Test Perlin noise")
	public void testPerlin() {
		JRand rand = new JRand(1L);
		OctavePerlinNoiseSampler perlinNoiseSampler = new OctavePerlinNoiseSampler(rand, 1);
		assertEquals(0.10709059654197703, perlinNoiseSampler.sample(0, 0, 0));
	}

	@Test
	public void testPerlinDefaultY() {
		OctavePerlinNoiseSampler octaves = new OctavePerlinNoiseSampler(new JRand(42L), 8);
		double x = -123.75D;
		double z = 20_000_000.5D;
		for (double minY : new double[] {0.0D, 1.0D, -0.125D}) {
			double expected = 0.0D;
			for (int i = 0; i < octaves.getCount(); i++) {
				PerlinNoiseSampler sampler = octaves.getOctave(i);
				double scale = 1 << i;
				expected += sampler.sample(MathHelper.maintainPrecision(x / scale), -sampler.originY, MathHelper.maintainPrecision(z / scale), 1.0D / scale, minY / scale) * scale;
			}
			assertEquals(expected, octaves.sample(x, 10.0D, z, 1.0D, minY, true));
		}
	}

	@Test
	public void testPerlinSteppedHeight() {
		PerlinNoiseSampler sampler = new PerlinNoiseSampler(new JRand(0L));
		double x = -257.75D - sampler.originX;
		double y = -0.25D - sampler.originY;
		double z = 255.125D - sampler.originZ;

		assertEquals(0.31774427567142993, sampler.sample(x, y, z, 0.25D, 0.3125D));
		assertEquals(0.7147115789121017, sampler.sample(x, y, z, 0.25D, 1.0D));
		assertEquals(-0.07922302756924182, sampler.sample(x, y, z, 0.25D, -0.125D));
	}

	@Test
	public void testPerlinSignedZeroAtCellCorner() {
		PerlinNoiseSampler sampler = new PerlinNoiseSampler(new JRand(0L));
		assertEquals(-0.0D, sampler.sample(-12 - sampler.originX, -11 - sampler.originY, 3 - sampler.originZ, 0, 0));
	}

	@Test
	@DisplayName("Test Perlin Octaves noise")
	public void testPerlinOctaves() {
		JRand rand = new JRand(1L);
		OctavePerlinNoiseSampler perlinNoiseSampler = new OctavePerlinNoiseSampler(rand, Arrays.stream(new int[] {1, 2}));
		double score = 0.0D;
		int bound = 100;
		for(int x = 0; x < bound; x++) {
			for(int y = 0; y < bound; y++) {
				for(int z = 0; z < bound; z++) {
					score += perlinNoiseSampler.sample(x, y, z);
				}
			}
		}
		assertEquals(2.5123135162530326, score);
	}


	@Test
	@DisplayName("Test Simplex noise")
	public void testSimplex() {
		JRand rand = new JRand(12);
		SimplexNoiseSampler simplexNoiseSampler = new SimplexNoiseSampler(rand);
		assertEquals(0.8331228771221665, simplexNoiseSampler.sample2D(0.5, 100));
		assertEquals(-0.047980544000000055, simplexNoiseSampler.sample3D(0.5, 0.6, 100.0));
	}

	@Test
	@DisplayName("Test Simplex Octaves noise")
	public void testSimplexOctaves() {
		JRand rand = new JRand(1L);
		OctaveSimplexNoiseSampler octaveSimplexNoiseSampler = new OctaveSimplexNoiseSampler(rand, 2);
		double score = 0.0D;
		int bound = 100;
		for(int x = 0; x < bound; x++) {
			for(int y = 0; y < bound; y++) {
				score += octaveSimplexNoiseSampler.sample(x, y);
			}
		}
		assertEquals(99.12262841409274, score); // this is unvalidated behavior but non regressive at least
	}

}
