package com.lab.diamond.parser;

import com.lab.diamond.model.DiamondFund;
import java.io.InputStream;

public interface GemParser {
    DiamondFund parse(InputStream inputStream);
}