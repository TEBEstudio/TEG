package pl.tebestudio.teg

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import java.time.*

class ReportTest {
    private val parent = DemoProfile.PARENT
    private val child = DemoProfile.CHILD
    private val start = Instant.parse("2026-03-31T12:00:00Z")
    private val day = LocalDate.parse("2026-03-31")
    private var time = start
    private val clock = object : Clock() {
        override fun instant() = time
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = fixed(time, zone)
    }
    private fun ledger(test: (DemoStore) -> Unit) {
        DemoStore(InstrumentationRegistry.getInstrumentation().targetContext, null, false, clock).use { db ->
            check(db.createFamily(parent, FamilySettings("Test","Owner","PLN","Europe/Warsaw")))
            for (name in listOf("Alpha","Beta"))
                check(db.saveChild(parent, db.children(), Child(0,name,null,null,true)))
            test(db)
        }
    }

    @Test fun familyNetAndAccess() = ledger { db ->
        val range = ReportRange(day,day)
        var s = db.cash(parent, db.read(), Kind.DEPOSIT, 6000, "Test")
        s = db.enableTransfers(parent,s,true)
        s = db.transfer(child,s,s.recipients.single(),1000,"")
        db.decide(parent,s,s.pending.single().id,Decision.APPROVE)
        assertThrows(IllegalArgumentException::class.java) { db.report(child,null,range) }
        assertThrows(IllegalArgumentException::class.java) { db.report(child,2,range) }
        assertThrows(IllegalArgumentException::class.java) { db.report(DemoProfile.SECOND,1,range) }
        assertEquals(5000L,db.report(child,1,range).closing)
        val all = db.report(parent,null,range)
        assertEquals(6000L,all.amount("DEPOSIT/POSTED"))
        assertEquals(6000L,all.closing)
        assertEquals(1000L,all.transfersIn)
        assertEquals(all.transfersIn,all.transfersOut)
        assertNull(all.average)
    }

    @Test fun datesAndSafeMultiPageExport() = ledger { db ->
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val today = day.plusDays(2)
        assertEquals(day,RangeKind.MONTH.range(day,today,today)!!.through)
        assertEquals(day.minusDays(1),RangeKind.WEEK.range(day,today,today)!!.from)
        assertEquals(day.withDayOfYear(1),RangeKind.YEAR.range(day,today,today)!!.from)
        assertNull(RangeKind.CUSTOM.range(today,day,today))
        db.cash(parent,db.read(),Kind.DEPOSIT,6000,"Test")
        val rows = db.report(parent,null,ReportRange(day,day)).rows(context) +
            List(70) { ReportRow(" =1+1","a,\"b\"") }
        val stream = java.io.ByteArrayOutputStream()
        rows.writeCsv(context,stream)
        val csv = stream.toString("UTF-8")
        assertTrue(csv.contains("60.00 PLN") && csv.contains("' =1+1") && csv.contains("a,\"\"b\"\""))
        val file = java.io.File.createTempFile("report",".pdf",context.cacheDir)
        try {
            file.outputStream().use { rows.writePdf(context,it) }
            val descriptor = android.os.ParcelFileDescriptor.open(file,android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            android.graphics.pdf.PdfRenderer(descriptor).use { pdf ->
                assertTrue(pdf.pageCount >= 3)
                pdf.openPage(0).use { assertEquals(595,it.width) }
            }
        } finally { file.delete() }
    }

    @Test fun twoReturnsOneRunAndNoReviewTime() = ledger { db ->
        var s = db.read()
        repeat(3) { n ->
            s = db.act(child,DemoTask.TABLE,s)
            time = time.plusSeconds(5)
            s = db.act(child,DemoTask.TABLE,s)
            time = time.plusSeconds(60)
            s = if (n < 2) db.act(parent,DemoTask.TABLE,s,Review.RETURN,"Test")
                else db.act(parent,DemoTask.TABLE,s)
        }
        val report = db.report(parent,1,ReportRange(day,day))
        assertEquals(2,report.returns)
        assertEquals(1,report.revised)
        assertEquals(1,report.work.size)
        assertEquals(15000L,report.average)
        assertEquals(5L,report.earned)
    }

    @Test fun acR15OpeningPlusDepositExchangeWithdrawalAndPostedInterest() = ledger { db ->
        var s = db.setInterest(parent,db.read(),false,2000)
        db.cash(parent,s,Kind.DEPOSIT,25000,"Test")
        time = Instant.parse("2026-04-30T22:00:00Z")
        s = db.cash(parent,db.read(),Kind.DEPOSIT,15000,"Test")
        s = db.bonus(parent,s,10,"Test")
        s = db.configure(parent,s,false,Rate(5,10000))
        s = db.exchange(child,s,2)
        s = db.decide(parent,s,s.pending.single().id,Decision.APPROVE)
        s = db.cash(child,s,Kind.WITHDRAWAL,8000,"")
        val withdrawal = s.pending.single().id
        s = db.decide(parent,s,withdrawal,Decision.APPROVE)
        val may = LocalDate.parse("2026-05-01")
        val range = ReportRange(may,may)
        assertEquals(0L,db.report(parent,1,range).amount("WITHDRAWAL/POSTED"))
        db.decide(parent,s,withdrawal,Decision.HAND_OVER)
        val report = db.report(parent,1,range)
        assertFalse(report.partial)
        assertEquals(25000L,report.opening)
        assertEquals(15000L,report.amount("DEPOSIT/POSTED"))
        assertEquals(20000L,report.amount("EXCHANGE/POSTED"))
        assertEquals(-8000L,report.amount("WITHDRAWAL/POSTED"))
        assertEquals(411L,report.amount("interest/post"))
        assertEquals(52411L,report.closing)
        assertEquals(10L,report.earned)
        assertEquals(0L,report.points)
        assertEquals(1,db.inbox(child).items.count { it.topic == Topic.REPORT && it.reference == "2026-04" })
    }

    @Test fun historicalAllocationDebtAndCorrection() = ledger { db ->
        var s = db.cash(parent, db.read(), Kind.DEPOSIT, 6000, "Test")
        val deposit = s.requests.single().id
        s = db.createGoal(child,s,"Test",5000,true)
        s = db.allocate(child,s,s.goals.single().id,1000)
        s = db.borrow(child,db.loanLimit(parent,s,60000),60000,"Test")
        val id = s.pending.single().id
        s = db.offer(parent,s,id,LoanTerms(6,1000,ArrearsPolicy.MANUAL))
        db.decide(parent,db.acceptTerms(child,s,id),id,Decision.APPROVE)
        val range = ReportRange(day,day)
        val march = db.report(parent,1,range)
        assertEquals(60000L,march.principal)
        time = start.plusSeconds(86400)
        s = db.repay(child,db.read(),id,10000)
        s = db.decide(parent,s,s.pending.single().id,Decision.APPROVE)
        s = db.allocate(child,s,s.goals.single().id,1000)
        s = db.correct(parent,s,deposit,2000,"Test")
        db.decide(parent,s,s.pending.single().id,Decision.APPROVE)
        val again = db.report(parent,1,range)
        assertEquals(1000L,again.goals)
        assertEquals(march.principal,again.principal)
        assertEquals(march.closing,again.closing)
        assertTrue(again.revision > march.revision)
        assertEquals(deposit,again.laterCorrections.single().original)
        val april = db.report(parent,1,ReportRange(day.plusDays(1),day.plusDays(1)))
        assertEquals(march.closing,april.opening)
        assertEquals(10000L,april.principalPaid + april.interestPaid)
        assertEquals(2000L,april.goals)
        assertEquals(-2000L,april.corrections.single().minor)
    }
}
