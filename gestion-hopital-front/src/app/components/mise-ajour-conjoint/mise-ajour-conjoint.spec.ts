import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MiseAjourConjoint } from './mise-ajour-conjoint';

describe('MiseAjourConjoint', () => {
  let component: MiseAjourConjoint;
  let fixture: ComponentFixture<MiseAjourConjoint>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MiseAjourConjoint],
    }).compileComponents();

    fixture = TestBed.createComponent(MiseAjourConjoint);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
