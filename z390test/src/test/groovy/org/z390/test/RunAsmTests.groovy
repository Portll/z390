package org.z390.test

import org.junit.jupiter.api.Test

class RunAsmTests extends z390Test {

    var options = ['trace', 'noloadhigh', "SYSMAC(${basePath("mac")})", "SYSCPY(${basePath("mac")})"]
    var optionsRmode31 = ['trace', 'noloadhigh', 'rmode31', "SYSMAC(${basePath("mac")})", "SYSCPY(${basePath("mac")})"]
    var optionsNoinit = ['trace', 'noinit', "SYSMAC(${basePath("mac")})", "SYSCPY(${basePath("mac")})"]
    var optionsNoinitMem32 = ['trace', 'noinit', "mem(32)", "SYSMAC(${basePath("mac")})", "SYSCPY(${basePath("mac")})"]
    var optionsNoinitNoloadhigh = ['trace', 'noinit', 'noloadhigh', "SYSMAC(${basePath("mac")})", "SYSCPY(${basePath("mac")})"]
    var optionsNoinitNoloadhighMem32 = ['trace', 'noinit', 'noloadhigh', "mem(32)", "SYSMAC(${basePath("mac")})", "SYSCPY(${basePath("mac")})"]

    @Test
    void test_TESTINS1() {
        int rc = this.asm(basePath("tests", "TESTINS1"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTINS2() {
        int rc = this.asmlg(basePath("tests", "TESTINS2"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTINS3() {
        int rc = this.asmlg(basePath("tests", "TESTINS3"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTINS4() {
        int rc = this.asmlg(basePath("tests", "TESTINS4"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTINS5() {
        int rc = this.asmlg(basePath("tests", "TESTINS5"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTDFP1() {
        int rc = this.asmlg(basePath("tests", "TESTDFP1"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTDFP2() {
        int rc = this.asmlg(basePath("tests", "TESTDFP2"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTLITS() {
        int rc = this.asmlg(basePath("tests", "TESTLITS"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TEDIT() {
        int rc = this.asmlg(basePath("tests", "TEDIT"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTFPC1() {
        env.put('RT1OUT', basePath('tests', 'TESTFPC1.TST'))
        int rc = this.asmlg(basePath("tests", "TESTFPC1"), *options, "SYSOBJ(+${basePath("linklib")})", 'optable(z390) notrace')
        this.printOutput()
        assert rc == 0
        // Load files to fileData
        loadFile(basePath("tests", "TESTFPC1.TF1"), 'TF1')
        loadFile(basePath("tests", "TESTFPC1.TST"), 'TST')
        // Check files equal
        assert fileData.get('TF1') == fileData.get('TST')
    }
    @Test
    void test_TESTFPC2() {
        env.put('RT1OUT', basePath('tests', 'TESTFPC2.TST'))
        int rc = this.asmlg(basePath("tests", "TESTFPC2"), *options, "SYSOBJ(+${basePath("linklib")})", 'optable(z390) notrace')
        this.printOutput()
        assert rc == 0
        // Load files to fileData
        loadFile(basePath("tests", "TESTFPC2.TF1"), 'TF1')
        loadFile(basePath("tests", "TESTFPC2.TST"), 'TST')
        // Check files equal
        assert fileData.get('TF1') == fileData.get('TST')
    }
    @Test
    void test_TESTAMPS() {
        int rc = this.asmlg(basePath("rt", "mlc", "TESTAMPS"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS215() {
        int rc = this.asmlg(basePath("rt", "mlc", "IS215"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS596() {
        int rc = this.asmlg(basePath("rt", "mlc", "IS596"), *optionsNoinitNoloadhigh)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS658() {
        int rc = this.asml(basePath("rt", "mlc", "IS658LD"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asmlg(basePath("rt", "mlc", "IS658"), *optionsNoinitNoloadhigh)
        this.printOutput()
        assert rc == 0
        rc = this.asmlg(basePath("rt", "mlc", "IS658"), *optionsNoinit)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS659() {
        int rc = this.asmlg(basePath("rt", "mlc", "IS659"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS660() {
        int rc = this.asmlg(basePath("rt", "mlc", "IS660"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS714_1() {
        int rc = this.asml(basePath("rt", "mlc", "T714M1"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M2"), *optionsRmode31)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M3"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714B"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asmlg(basePath("rt", "mlc", "T714A"), *optionsNoinitNoloadhigh)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS714_2() {
        int rc = this.asml(basePath("rt", "mlc", "T714M1"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M2"), *optionsRmode31)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M3"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714B"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asmlg(basePath("rt", "mlc", "T714A"), *optionsNoinitNoloadhighMem32)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS714_3() {
        int rc = this.asml(basePath("rt", "mlc", "T714M1"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M2"), *optionsRmode31)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M3"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714B"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asmlg(basePath("rt", "mlc", "T714A"), *optionsNoinit)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS714_4() {
        int rc = this.asml(basePath("rt", "mlc", "T714M1"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M2"), *optionsRmode31)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714M3"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asml(basePath("rt", "mlc", "T714B"), *options)
        this.printOutput()
        assert rc == 0
        rc = this.asmlg(basePath("rt", "mlc", "T714A"), *optionsNoinitMem32)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_IS750() {
        int rc = this.asm(basePath("rt", "mlc", "IS750"))
        this.printOutput()
        assert rc == 12   // Check return code
        assert this.fileData['ERR'].contains("AZ390I field 2 length = 9 must be no more than 8"), "First MP not assembled with expected error"
        assert this.fileData['ERR'].contains("AZ390I field 2 length = 4 must be less than field 1 length = 4"), "Second MP not assembled with expected error"
        assert this.fileData['ERR'].contains("AZ390I field 2 length = 10 must be no more than 8"), "First DP not assembled with expected error"
        assert this.fileData['ERR'].contains("AZ390I field 2 length = 5 must be less than field 1 length = 5"), "Second DP not assembled with expected error"
    }
    @Test
    void test_IS704() {
        int rc = this.asm(basePath("rt", "mlc", "IS704"), 'optable(z390)', 'notiming')
        this.printOutput()
        assert rc == 12   // Check return code
        // Compare AZ390 diagnostic lines only (filter out MZ390 framing + FID= path)
        loadFile(basePath("rt", "mlc", "IS704.TF1"), 'TF1')
        def expected = fileData.get('TF1').readLines()
        def errLines = fileData.get('ERR').readLines()
                .findAll { !it.contains('MZ390') && !it.contains('FID=') }
        assert expected == errLines, "IS704.ERR diagnostics differ from IS704.TF1"
    }
    @Test
    void test_IS12() { // #12 default z390.OPT is read from the install directory only
        // a z390.OPT in a current directory other than the install directory is not applied
        var cmd = ["java", "-classpath", basePath('z390.jar'), 'mz390', basePath("rt", "mlc", "IS12"), 'notiming']
        var proc = cmd.execute(this.getEnvList(), new File(basePath("rt", "mlc", "IS12CWD")))
        var sout = new StringBuilder()
        var serr = new StringBuilder()
        proc.consumeProcessOutput(sout, serr)
        proc.waitForOrKill(this.cmdTimeMs)
        this.stdout += sout
        this.stderr += serr
        assert proc.exitValue() == 0, "z390.OPT in current directory was applied"
        // the same file passed explicitly with @ is applied: MNOTE 16
        int rc = this.asm(basePath("rt", "mlc", "IS12"), "@${basePath("rt", "mlc", "IS12CWD", "z390.OPT")}", 'notiming')
        this.printOutput()
        assert rc == 16, "z390.OPT passed with @ was not applied"
        // z390.OPT in the install directory is applied, also when the jar path has .. as the launchers pass it
        File installDir = File.createTempDir()
        try {
            new File(installDir, "bat").mkdir()
            new File(installDir, "z390.jar").bytes = new File(basePath('z390.jar')).bytes
            new File(installDir, "z390.OPT").text = new File(basePath("rt", "mlc", "IS12CWD", "z390.OPT")).text
            String jarPath = [installDir.path, "bat", "..", "z390.jar"].join(File.separator)
            cmd = ["java", "-classpath", jarPath, 'mz390', basePath("rt", "mlc", "IS12"), 'notiming']
            proc = cmd.execute(this.getEnvList(), new File(basePath()))
            sout = new StringBuilder()
            serr = new StringBuilder()
            proc.consumeProcessOutput(sout, serr)
            proc.waitForOrKill(this.cmdTimeMs)
            this.stdout += sout
            this.stderr += serr
            assert proc.exitValue() == 16, "z390.OPT in install directory ${jarPath} was not applied"
        } finally {
            installDir.deleteDir()
        }
        // the same when a directory in the install path ends in . (Windows drops a trailing . from directory names)
        if (!System.getProperty("os.name").startsWith('Windows')) {
            installDir = File.createTempDir()
            try {
                File dotDir = new File(installDir, "dot.")
                new File(dotDir, "bash").mkdirs()
                new File(dotDir, "z390.jar").bytes = new File(basePath('z390.jar')).bytes
                new File(dotDir, "z390.OPT").text = new File(basePath("rt", "mlc", "IS12CWD", "z390.OPT")).text
                String jarPath = [dotDir.path, "bash", "..", "z390.jar"].join(File.separator)
                cmd = ["java", "-classpath", jarPath, 'mz390', basePath("rt", "mlc", "IS12"), 'notiming']
                proc = cmd.execute(this.getEnvList(), new File(basePath()))
                sout = new StringBuilder()
                serr = new StringBuilder()
                proc.consumeProcessOutput(sout, serr)
                proc.waitForOrKill(this.cmdTimeMs)
                this.stdout += sout
                this.stderr += serr
                assert proc.exitValue() == 16, "z390.OPT in install directory ${jarPath} was not applied"
            } finally {
                installDir.deleteDir()
            }
        }
    }
    @Test
    void test_IS943() { // just assemble - no linkage or execution needed for this test
        int rc = this.asm(basePath("rt", "mlc", "IS943"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_GETMINI() {
        int rc = this.asmlg(basePath("rt", "mlc", "GETMINI"), *options, 'optable(z390)', "SYSOBJ(${basePath("linklib")})")
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTDC1() {
        int rc = this.asmlg(basePath("rt", "mlc", "TESTDC1"), *options, 'optable(z390)', "SYSOBJ(${basePath("linklib")})")
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTASC1() {
        int rc = this.asmlg(basePath("rt", "mlc", "TESTASC1"), *options, 'ASCII', 'optable(z390)', "SYSOBJ(${basePath("linklib")})")
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTDC2() {
        int rc = this.asmlg(basePath("rt", "mlc", "TESTDC2"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTDC3() {
        int rc = this.asmlg(basePath("rt", "mlc", "TESTDC3"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TESTX2C() {
        int rc = this.asml(basePath("rt", "mlc", "TESTX2C"), *options, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TB2CX2C() {
        int rc = this.asmlg(basePath("rt", "mlc", "TB2CX2C"), *options)
        this.printOutput()
        assert rc == 0
    }
    @Test
    void test_TLPSW() {
        int rc = this.asmlg(basePath("rt", "mlc", "TLPSW"), *options)
        this.printOutput()
        assert rc == 0
        assert this.fileData['LOG'].contains("LPSW S0C2 trapped"), "S0C2 Abend was not trapped"
    }
    @Test
    void test_ZOPCHECK() {
        var syscpyOption = "SYSCPY(${basePath('zopcheck')}+${basePath('mac')})"
        this.env = ['SNAPOUT': basePath('zopcheck', 'SNAPOUT.TXT')]
        int rc = this.asmlg(basePath("zopcheck", "ZOPCHECK"), *options, 'bal', syscpyOption, 'optable(z390)')
        this.printOutput()
        assert rc == 0
    }
}
