package com.tomevoll.routerreborn.renderer.registry;

import com.tomevoll.routerreborn.renderer.ModelbakeClass;

public class MyModelRenderer {
	public ModelbakeClass	renderer;
	public String			res;

	public MyModelRenderer(String res, ModelbakeClass renderer) {
		this.res = res;
		this.renderer = renderer;
	}
}
