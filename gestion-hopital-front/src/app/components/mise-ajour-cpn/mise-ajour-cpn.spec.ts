import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MiseAjourCpn } from './mise-ajour-cpn';

describe('MiseAjourCpn', () => {
  let component: MiseAjourCpn;
  let fixture: ComponentFixture<MiseAjourCpn>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MiseAjourCpn],
    }).compileComponents();

    fixture = TestBed.createComponent(MiseAjourCpn);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
