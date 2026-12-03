
import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild
} from '@angular/core';

import { RouterLink } from '@angular/router';
import * as echarts from 'echarts';
import type { ECharts, EChartsOption } from 'echarts';

interface Transaction {
  description: string;
  reference: string;
  date: string;
  amount: number;
  type: 'income' | 'expense';
  status: 'Completed' | 'Pending';
}

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements AfterViewInit, OnDestroy {

  @ViewChild('incomeExpenseChart')
  private incomeExpenseChart!: ElementRef<HTMLDivElement>;

  @ViewChild('cashFlowChart')
  private cashFlowChart!: ElementRef<HTMLDivElement>;

  @ViewChild('expenseChart')
  private expenseChart!: ElementRef<HTMLDivElement>;

  private charts: ECharts[] = [];
  private resizeObserver?: ResizeObserver;

  protected readonly kpis = [
    {
      title: 'Total Receivables',
      amount: '₹2,45,000',
      change: '+12.5%',
      description: 'Compared to last month',
      icon: '↗',
      color: 'blue',
      positive: true
    },
    {
      title: 'Sales This Month',
      amount: '₹4,80,000',
      change: '+8.2%',
      description: 'Compared to last month',
      icon: '₹',
      color: 'green',
      positive: true
    },
    {
      title: 'Total Payables',
      amount: '₹1,35,000',
      change: '+5.4%',
      description: 'Compared to last month',
      icon: '↙',
      color: 'purple',
      positive: false
    },
    {
      title: 'Net Cash Flow',
      amount: '₹1,85,000',
      change: '+15.8%',
      description: 'Compared to last month',
      icon: '⇄',
      color: 'teal',
      positive: true
    }
  ];

  protected readonly transactions: Transaction[] = [
    {
      description: 'Client Payment',
      reference: 'INV-2026-024',
      date: '17 Nov 2026',
      amount: 45000,
      type: 'income',
      status: 'Completed'
    },
    {
      description: 'Office Supplies',
      reference: 'PUR-2026-018',
      date: '16 Nov 2026',
      amount: 12500,
      type: 'expense',
      status: 'Completed'
    },
    {
      description: 'Product Sales',
      reference: 'INV-2026-023',
      date: '15 Nov 2026',
      amount: 32000,
      type: 'income',
      status: 'Completed'
    },
    {
      description: 'Monthly Rent',
      reference: 'EXP-2026-012',
      date: '14 Nov 2026',
      amount: 18000,
      type: 'expense',
      status: 'Pending'
    },
    {
      description: 'Service Payment',
      reference: 'INV-2026-022',
      date: '13 Nov 2026',
      amount: 28000,
      type: 'income',
      status: 'Completed'
    }
  ];

  ngAfterViewInit(): void {
    this.initializeCharts();

    if (typeof ResizeObserver !== 'undefined') {
      this.resizeObserver = new ResizeObserver(() => {
        this.charts.forEach(chart => chart.resize());
      });

      this.charts.forEach(chart => {
        this.resizeObserver?.observe(chart.getDom());
      });
    }
  }

  ngOnDestroy(): void {
    this.resizeObserver?.disconnect();

    this.charts.forEach(chart => chart.dispose());
    this.charts = [];
  }

  private initializeCharts(): void {
    this.initializeIncomeExpenseChart();
    this.initializeCashFlowChart();
    this.initializeExpenseChart();
  }

  private initializeIncomeExpenseChart(): void {
    const chart = echarts.init(
      this.incomeExpenseChart.nativeElement
    );

    const options: EChartsOption = {
      tooltip: {
        trigger: 'axis',
        valueFormatter: value =>
          `₹${Number(value).toLocaleString('en-IN')}`
      },
      legend: {
        bottom: 0,
        data: ['Income', 'Expenses'],
        itemWidth: 10,
        itemHeight: 10,
        textStyle: {
          color: '#64748B',
          fontSize: 11
        }
      },
      grid: {
        left: 55,
        right: 20,
        top: 20,
        bottom: 55
      },
      xAxis: {
        type: 'category',
        data: ['May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct'],
        axisTick: { show: false },
        axisLine: {
          lineStyle: { color: '#E2E8F0' }
        },
        axisLabel: { color: '#64748B' }
      },
      yAxis: {
        type: 'value',
        splitLine: {
          lineStyle: { color: '#F1F5F9' }
        },
        axisLabel: {
          color: '#64748B',
          formatter: (value: number) => `₹${value / 1000}k`
        }
      },
      series: [
        {
          name: 'Income',
          type: 'bar',
          data: [85000, 92000, 78000, 110000, 98000, 125000],
          barMaxWidth: 22,
          itemStyle: {
            color: '#2563EB',
            borderRadius: [4, 4, 0, 0]
          }
        },
        {
          name: 'Expenses',
          type: 'bar',
          data: [42000, 51000, 48000, 62000, 55000, 68000],
          barMaxWidth: 22,
          itemStyle: {
            color: '#15803D',
            borderRadius: [4, 4, 0, 0]
          }
        }
      ]
    };

    chart.setOption(options);
    this.charts.push(chart);
  }

  private initializeCashFlowChart(): void {
    const chart = echarts.init(
      this.cashFlowChart.nativeElement
    );

    const options: EChartsOption = {
      tooltip: {
        trigger: 'axis',
        valueFormatter: value =>
          `₹${Number(value).toLocaleString('en-IN')}`
      },
      grid: {
        left: 55,
        right: 20,
        top: 20,
        bottom: 30
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: ['May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct'],
        axisTick: { show: false },
        axisLine: {
          lineStyle: { color: '#E2E8F0' }
        },
        axisLabel: { color: '#64748B' }
      },
      yAxis: {
        type: 'value',
        splitLine: {
          lineStyle: { color: '#F1F5F9' }
        },
        axisLabel: {
          color: '#64748B',
          formatter: (value: number) => `₹${value / 1000}k`
        }
      },
      series: [
        {
          name: 'Cash Flow',
          type: 'line',
          smooth: true,
          data: [32000, 41000, 30000, 52000, 46000, 62000],
          symbol: 'circle',
          symbolSize: 7,
          lineStyle: {
            width: 3,
            color: '#2563EB'
          },
          itemStyle: {
            color: '#2563EB'
          },
          areaStyle: {
            color: 'rgba(37, 99, 235, 0.08)'
          }
        }
      ]
    };

    chart.setOption(options);
    this.charts.push(chart);
  }

  private initializeExpenseChart(): void {
    const chart = echarts.init(
      this.expenseChart.nativeElement
    );

    const expenseData = [
      { value: 45000, name: 'Inventory', itemStyle: { color: '#2563EB' } },
      { value: 25000, name: 'Salaries', itemStyle: { color: '#0D9488' } },
      { value: 15000, name: 'Rent', itemStyle: { color: '#7C3AED' } },
      { value: 8000, name: 'Utilities', itemStyle: { color: '#DC2626' } },
      { value: 7000, name: 'Other', itemStyle: { color: '#94A3B8' } }
    ];

    const totalExpenses = expenseData.reduce(
      (total, item) => total + item.value,
      0
    );

    const options: EChartsOption = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: ₹{c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 0,
        top: 'center',
        itemWidth: 10,
        itemHeight: 10,
        itemGap: 14,
        textStyle: {
          color: '#64748B',
          fontSize: 11
        }
      },
      series: [
        {
          name: 'Expenses',
          type: 'pie',
          radius: ['55%', '75%'],
          center: ['34%', '50%'],
          avoidLabelOverlap: true,
          label: {
            show: true,
            position: 'center',
            formatter: `Total\n₹${totalExpenses.toLocaleString('en-IN')}`,
            fontSize: 14,
            fontWeight: 600,
            lineHeight: 22,
            color: '#0F172A'
          },
          labelLine: { show: false },
          data: expenseData
        }
      ]
    };

    chart.setOption(options);
    this.charts.push(chart);
  }
}
